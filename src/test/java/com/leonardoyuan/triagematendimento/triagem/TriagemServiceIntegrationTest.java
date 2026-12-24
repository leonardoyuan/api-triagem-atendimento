package com.leonardoyuan.triagematendimento.triagem;

import com.leonardoyuan.triagematendimento.TestcontainersConfiguration;
import com.leonardoyuan.triagematendimento.mensagem.CriarMensagemRequest;
import com.leonardoyuan.triagematendimento.mensagem.MensagemNaoEncontradaException;
import com.leonardoyuan.triagematendimento.mensagem.MensagemService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class TriagemServiceIntegrationTest {

	private static final Classificacao CLASSIFICACAO =
			new Classificacao(Categoria.ACESSO, Prioridade.ALTA, "Não consegue entrar", "Olá, vamos ajudar.");

	@Autowired
	private TriagemService triagemService;

	@Autowired
	private MensagemService mensagemService;

	@Autowired
	private TriagemRepository triagemRepository;

	@MockitoBean
	private ClassificadorDeMensagens classificador;

	@Test
	@DisplayName("Salva a classificação da IA, enviando só o texto da mensagem")
	void salvaTriagem() {
		Long mensagemId = criarMensagem();
		when(classificador.classificar("Não consigo entrar")).thenReturn(CLASSIFICACAO);

		triagemService.triar(mensagemId);

		Triagem salva = triagemService.buscar(mensagemId);
		assertThat(salva.getCategoria()).isEqualTo(Categoria.ACESSO);
		assertThat(salva.getPrioridade()).isEqualTo(Prioridade.ALTA);
		assertThat(salva.getAssunto()).isEqualTo("Não consegue entrar");
		assertThat(salva.getRespostaSugerida()).isEqualTo("Olá, vamos ajudar.");
	}

	@Test
	@DisplayName("Pedir a triagem duas vezes chama a IA só uma vez")
	void naoChamaIaDeNovo() {
		Long mensagemId = criarMensagem();
		when(classificador.classificar(any())).thenReturn(CLASSIFICACAO);

		Triagem primeira = triagemService.triar(mensagemId);
		Triagem segunda = triagemService.triar(mensagemId);

		assertThat(segunda.getId()).isEqualTo(primeira.getId());
		verify(classificador, times(1)).classificar(any());
	}

	@Test
	@DisplayName("Dois pedidos ao mesmo tempo: fica salva só uma triagem")
	void pedidosAoMesmoTempo() {
		Long mensagemId = criarMensagem();
		// Enquanto a IA responde, outro pedido salva a triagem primeiro
		when(classificador.classificar(any())).thenAnswer(chamada -> {
			triagemRepository.save(new Triagem(mensagemId, CLASSIFICACAO));
			return new Classificacao(Categoria.OUTROS, Prioridade.BAIXA, "Outro", "Outra");
		});

		Triagem resultado = triagemService.triar(mensagemId);

		assertThat(resultado.getCategoria()).isEqualTo(Categoria.ACESSO);
	}

	@Test
	@DisplayName("Se a IA falha, nada é salvo e a mensagem continua lá")
	void falhaDaIa() {
		Long mensagemId = criarMensagem();
		when(classificador.classificar(any())).thenThrow(new ClassificacaoException("fora do ar"));

		assertThatThrownBy(() -> triagemService.triar(mensagemId)).isInstanceOf(ClassificacaoException.class);

		assertThat(mensagemService.buscar(mensagemId)).isNotNull();
		assertThatThrownBy(() -> triagemService.buscar(mensagemId)).isInstanceOf(TriagemNaoEncontradaException.class);
	}

	@Test
	@DisplayName("Mensagem que não existe: erro sem chamar a IA")
	void mensagemInexistente() {
		assertThatThrownBy(() -> triagemService.triar(999_999L)).isInstanceOf(MensagemNaoEncontradaException.class);

		verifyNoInteractions(classificador);
	}

	private Long criarMensagem() {
		return mensagemService.receber(
				new CriarMensagemRequest("Maria", "maria@exemplo.com", "Não consigo entrar")).getId();
	}

}
