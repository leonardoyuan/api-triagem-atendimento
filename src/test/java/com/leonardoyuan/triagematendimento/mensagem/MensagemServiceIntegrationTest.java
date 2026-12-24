package com.leonardoyuan.triagematendimento.mensagem;

import com.leonardoyuan.triagematendimento.TestcontainersConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class MensagemServiceIntegrationTest {

	@Autowired
	private MensagemService mensagemService;

	@Test
	@DisplayName("Mensagem recebida fica salva no banco com todos os dados")
	void salvaEBuscaMensagem() {
		Long id = mensagemService.receber(
				new CriarMensagemRequest("Maria", "maria@exemplo.com", "Não consigo entrar na minha conta")).getId();

		Mensagem salva = mensagemService.buscar(id);

		assertThat(salva.getNomeCliente()).isEqualTo("Maria");
		assertThat(salva.getEmailCliente()).isEqualTo("maria@exemplo.com");
		assertThat(salva.getTexto()).isEqualTo("Não consigo entrar na minha conta");
		assertThat(salva.getCriadoEm()).isNotNull();
	}

	@Test
	@DisplayName("Buscar mensagem que não existe lança exceção")
	void buscarInexistente() {
		assertThatThrownBy(() -> mensagemService.buscar(999_999L))
				.isInstanceOf(MensagemNaoEncontradaException.class);
	}

}
