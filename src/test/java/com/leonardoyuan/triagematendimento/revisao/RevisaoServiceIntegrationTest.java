package com.leonardoyuan.triagematendimento.revisao;

import com.leonardoyuan.triagematendimento.TesteDeIntegracao;
import com.leonardoyuan.triagematendimento.mensagem.CriarMensagemRequest;
import com.leonardoyuan.triagematendimento.mensagem.MensagemNaoEncontradaException;
import com.leonardoyuan.triagematendimento.mensagem.MensagemService;
import com.leonardoyuan.triagematendimento.mensagem.StatusInvalidoException;
import com.leonardoyuan.triagematendimento.mensagem.StatusMensagem;
import com.leonardoyuan.triagematendimento.triagem.Categoria;
import com.leonardoyuan.triagematendimento.triagem.Classificacao;
import com.leonardoyuan.triagematendimento.triagem.ClassificadorDeMensagens;
import com.leonardoyuan.triagematendimento.triagem.Prioridade;
import com.leonardoyuan.triagematendimento.triagem.Triagem;
import com.leonardoyuan.triagematendimento.triagem.TriagemService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@TesteDeIntegracao
class RevisaoServiceIntegrationTest {

	private static final RevisarMensagemRequest APROVAR = new RevisarMensagemRequest("Carla", null, null, null);

	@Autowired
	private RevisaoService revisaoService;

	@Autowired
	private TriagemService triagemService;

	@Autowired
	private MensagemService mensagemService;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@MockitoBean
	private ClassificadorDeMensagens classificador;

	@Test
	@DisplayName("Enviar só o atendente aprova a sugestão da IA")
	void aprova() {
		Long id = criarMensagemTriada();

		revisaoService.revisar(id, APROVAR);

		Revisao revisao = revisaoService.buscar(id);
		assertThat(revisao.getResultado()).isEqualTo(ResultadoRevisao.APROVADA);
		assertThat(revisao.getAtendente()).isEqualTo("Carla");
		assertThat(revisao.getCategoria()).isEqualTo(Categoria.ACESSO);
		assertThat(revisao.getPrioridade()).isEqualTo(Prioridade.ALTA);
		assertThat(revisao.getResposta()).isEqualTo("Sugestão da IA");
		assertThat(statusDe(id)).isEqualTo(StatusMensagem.REVISADA);
	}

	@Test
	@DisplayName("Corrigir muda só o que foi enviado e guarda a sugestão original da IA")
	void corrige() {
		Long id = criarMensagemTriada();

		revisaoService.revisar(id, new RevisarMensagemRequest("Carla", Categoria.COBRANCA, null, null));

		Revisao revisao = revisaoService.buscar(id);
		assertThat(revisao.getResultado()).isEqualTo(ResultadoRevisao.CORRIGIDA);
		assertThat(revisao.getCategoria()).isEqualTo(Categoria.COBRANCA);
		assertThat(revisao.getResposta()).isEqualTo("Sugestão da IA");
		Triagem sugestao = triagemService.buscar(id);
		assertThat(sugestao.getCategoria()).isEqualTo(Categoria.ACESSO);
	}

	@Test
	@DisplayName("Em triagem manual, o atendente classifica do zero")
	void classificaDoZero() {
		Long id = criarMensagemEmTriagemManual();

		revisaoService.revisar(id,
				new RevisarMensagemRequest("Carla", Categoria.OUTROS, Prioridade.BAIXA, "Olá!"));

		assertThat(revisaoService.buscar(id).getResultado()).isEqualTo(ResultadoRevisao.MANUAL);
		assertThat(statusDe(id)).isEqualTo(StatusMensagem.REVISADA);
	}

	@Test
	@DisplayName("Em triagem manual faltando campos: erro, e a mensagem continua esperando")
	void manualIncompleta() {
		Long id = criarMensagemEmTriagemManual();

		assertThatThrownBy(() -> revisaoService.revisar(id,
				new RevisarMensagemRequest("Carla", Categoria.OUTROS, null, null)))
				.isInstanceOfSatisfying(RevisaoIncompletaException.class,
						ex -> assertThat(ex.getErros()).containsOnlyKeys("prioridade", "resposta"));

		assertThat(statusDe(id)).isEqualTo(StatusMensagem.TRIAGEM_MANUAL);
	}

	@Test
	@DisplayName("Mensagem que a IA ainda não classificou não pode ser revisada")
	void pendente() {
		Long id = criarMensagem();

		assertThatThrownBy(() -> revisaoService.revisar(id, APROVAR))
				.isInstanceOf(StatusInvalidoException.class)
				.hasMessageContaining("esperando a triagem");
	}

	@Test
	@DisplayName("Mensagem que não existe: erro")
	void inexistente() {
		assertThatThrownBy(() -> revisaoService.revisar(999_999L, APROVAR))
				.isInstanceOf(MensagemNaoEncontradaException.class);
	}

	@Test
	@DisplayName("10 atendentes revisando ao mesmo tempo: só um consegue")
	void revisoesAoMesmoTempo() throws Exception {
		Long id = criarMensagemTriada();
		CountDownLatch largada = new CountDownLatch(1);
		int sucessos = 0;
		int recusadas = 0;

		try (ExecutorService executor = Executors.newFixedThreadPool(10)) {
			List<Future<Revisao>> revisoes = new ArrayList<>();
			for (int i = 0; i < 10; i++) {
				String atendente = "Atendente " + i;
				revisoes.add(executor.submit(() -> {
					largada.await();
					return revisaoService.revisar(id, new RevisarMensagemRequest(atendente, null, null, null));
				}));
			}
			largada.countDown();
			for (Future<Revisao> revisao : revisoes) {
				try {
					revisao.get();
					sucessos++;
				} catch (ExecutionException ex) {
					assertThat(ex.getCause()).isInstanceOf(StatusInvalidoException.class);
					recusadas++;
				}
			}
		}

		assertThat(sucessos).isEqualTo(1);
		assertThat(recusadas).isEqualTo(9);
	}

	@Test
	@DisplayName("Depois da revisão manual, pedir a triagem não chama a IA nem desfaz a revisão")
	void triagemDepoisDaRevisao() {
		Long id = criarMensagemEmTriagemManual();
		revisaoService.revisar(id, new RevisarMensagemRequest("Carla", Categoria.OUTROS, Prioridade.BAIXA, "Olá!"));

		assertThatThrownBy(() -> triagemService.triar(id)).isInstanceOf(StatusInvalidoException.class);

		verifyNoInteractions(classificador);
		assertThat(statusDe(id)).isEqualTo(StatusMensagem.REVISADA);
	}

	private Long criarMensagem() {
		return mensagemService.receber(
				new CriarMensagemRequest("Maria", "maria@exemplo.com", "Não consigo entrar")).getId();
	}

	private Long criarMensagemTriada() {
		Long id = criarMensagem();
		when(classificador.classificar(any())).thenReturn(
				new Classificacao(Categoria.ACESSO, Prioridade.ALTA, "Não consegue entrar", "Sugestão da IA"));
		triagemService.triar(id);
		return id;
	}

	private Long criarMensagemEmTriagemManual() {
		Long id = criarMensagem();
		jdbcTemplate.update("UPDATE mensagem SET status = 'TRIAGEM_MANUAL' WHERE id = ?", id);
		return id;
	}

	private StatusMensagem statusDe(Long id) {
		return mensagemService.buscar(id).getStatus();
	}

}
