package com.leonardoyuan.triagematendimento.triagem;

import com.leonardoyuan.triagematendimento.TesteDeIntegracao;
import com.leonardoyuan.triagematendimento.mensagem.CriarMensagemRequest;
import com.leonardoyuan.triagematendimento.mensagem.Mensagem;
import com.leonardoyuan.triagematendimento.mensagem.MensagemService;
import com.leonardoyuan.triagematendimento.mensagem.StatusMensagem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Nos testes, a tarefa não roda sozinha: cada chamada de triarPendentes() é uma rodada. */
@TesteDeIntegracao
class TriagemAutomaticaIntegrationTest {

	private static final Classificacao CLASSIFICACAO =
			new Classificacao(Categoria.ACESSO, Prioridade.ALTA, "Não consegue entrar", "Olá, vamos ajudar.");

	@Autowired
	private TriagemAutomatica triagemAutomatica;

	@Autowired
	private TriagemService triagemService;

	@Autowired
	private MensagemService mensagemService;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@MockitoBean
	private ClassificadorDeMensagens classificador;

	@BeforeEach
	void limparBanco() {
		jdbcTemplate.update("DELETE FROM revisao");
		jdbcTemplate.update("DELETE FROM triagem");
		jdbcTemplate.update("DELETE FROM mensagem");
	}

	@Test
	@DisplayName("Mensagem nova é classificada sozinha, uma vez só")
	void triaMensagemNova() {
		Long id = criarMensagem("Não consigo entrar");
		when(classificador.classificar(any())).thenReturn(CLASSIFICACAO);

		triagemAutomatica.triarPendentes();
		triagemAutomatica.triarPendentes();

		assertThat(mensagemService.buscar(id).getStatus()).isEqualTo(StatusMensagem.TRIADA);
		assertThat(triagemService.buscar(id).getCategoria()).isEqualTo(Categoria.ACESSO);
		verify(classificador, times(1)).classificar(any());
	}

	@Test
	@DisplayName("Se a IA falha, espera um tempo antes de tentar de novo")
	void esperaAntesDeTentarDeNovo() {
		Long id = criarMensagem("Não consigo entrar");
		when(classificador.classificar(any())).thenThrow(new ClassificacaoException("fora do ar"));

		triagemAutomatica.triarPendentes();
		triagemAutomatica.triarPendentes();

		Mensagem mensagem = mensagemService.buscar(id);
		assertThat(mensagem.getStatus()).isEqualTo(StatusMensagem.PENDENTE);
		assertThat(mensagem.getTentativas()).isEqualTo(1);
		assertThat(mensagem.getProximaTentativaEm())
				.isBetween(Instant.now().plusSeconds(20), Instant.now().plusSeconds(30));
		verify(classificador, times(1)).classificar(any());
	}

	@Test
	@DisplayName("Quando a IA volta, a mensagem é classificada")
	void recuperaDepoisDaFalha() {
		Long id = criarMensagem("Não consigo entrar");
		when(classificador.classificar(any()))
				.thenThrow(new ClassificacaoException("fora do ar"))
				.thenReturn(CLASSIFICACAO);

		triagemAutomatica.triarPendentes();
		passarOTempoDeEspera();
		triagemAutomatica.triarPendentes();

		assertThat(mensagemService.buscar(id).getStatus()).isEqualTo(StatusMensagem.TRIADA);
	}

	@Test
	@DisplayName("Depois de 5 falhas vai para triagem manual e a IA não é mais chamada")
	void vaiParaTriagemManual() {
		Long id = criarMensagem("Não consigo entrar");
		when(classificador.classificar(any())).thenThrow(new ClassificacaoException("fora do ar"));

		for (int rodada = 0; rodada < 7; rodada++) {
			triagemAutomatica.triarPendentes();
			passarOTempoDeEspera();
		}

		assertThat(mensagemService.buscar(id).getStatus()).isEqualTo(StatusMensagem.TRIAGEM_MANUAL);
		assertThat(mensagemService.listar(StatusMensagem.TRIAGEM_MANUAL))
				.extracting(Mensagem::getId).containsExactly(id);
		verify(classificador, times(5)).classificar(any());
	}

	@Test
	@DisplayName("Falha em uma mensagem não atrapalha as outras")
	void falhaNaoAtrapalhaAsOutras() {
		Long comFalha = criarMensagem("mensagem que falha");
		Long normal = criarMensagem("mensagem normal");
		when(classificador.classificar("mensagem que falha")).thenThrow(new IllegalStateException("erro inesperado"));
		when(classificador.classificar("mensagem normal")).thenReturn(CLASSIFICACAO);

		triagemAutomatica.triarPendentes();

		assertThat(mensagemService.buscar(comFalha).getStatus()).isEqualTo(StatusMensagem.PENDENTE);
		assertThat(mensagemService.buscar(normal).getStatus()).isEqualTo(StatusMensagem.TRIADA);
	}

	@Test
	@DisplayName("Mensagem em triagem manual ainda pode ser classificada pela IA a pedido")
	void triagemAPedidoDepoisDaManual() {
		Long id = criarMensagem("Não consigo entrar");
		when(classificador.classificar(any())).thenThrow(new ClassificacaoException("fora do ar"));
		for (int rodada = 0; rodada < 5; rodada++) {
			triagemAutomatica.triarPendentes();
			passarOTempoDeEspera();
		}
		doReturn(CLASSIFICACAO).when(classificador).classificar(any());

		triagemService.triar(id);

		assertThat(mensagemService.buscar(id).getStatus()).isEqualTo(StatusMensagem.TRIADA);
	}

	private void passarOTempoDeEspera() {
		jdbcTemplate.update("UPDATE mensagem SET proxima_tentativa_em = now() - interval '1 second'");
	}

	private Long criarMensagem(String texto) {
		return mensagemService.receber(new CriarMensagemRequest("Maria", "maria@exemplo.com", texto)).getId();
	}

}
