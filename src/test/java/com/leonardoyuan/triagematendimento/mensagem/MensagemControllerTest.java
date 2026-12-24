package com.leonardoyuan.triagematendimento.mensagem;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MensagemController.class)
class MensagemControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private MensagemService mensagemService;

	@Test
	@DisplayName("POST /mensagens válido: 201 com Location e a mensagem no corpo")
	void receberRetorna201() throws Exception {
		when(mensagemService.receber(any())).thenReturn(mensagem(1L));

		mockMvc.perform(post("/mensagens")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"nomeCliente": "Maria", "emailCliente": "maria@exemplo.com", "texto": "Fui cobrada duas vezes"}
								"""))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", "http://localhost/mensagens/1"))
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.texto").value("Fui cobrada duas vezes"))
				.andExpect(jsonPath("$.status").value("PENDENTE"));
	}

	@Test
	@DisplayName("POST /mensagens inválido: 400 listando cada campo, sem chamar o service")
	void receberComDadosInvalidosRetorna400() throws Exception {
		mockMvc.perform(post("/mensagens")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"nomeCliente": "", "emailCliente": "nao-e-email", "texto": "%s"}
								""".formatted("a".repeat(2001))))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.erros.nomeCliente").value("é obrigatório"))
				.andExpect(jsonPath("$.erros.emailCliente").value("deve ser um e-mail válido"))
				.andExpect(jsonPath("$.erros.texto").value("deve ter no máximo 2000 caracteres"));

		verifyNoInteractions(mensagemService);
	}

	@Test
	@DisplayName("GET /mensagens/{id} existente: 200")
	void buscarRetorna200() throws Exception {
		when(mensagemService.buscar(1L)).thenReturn(mensagem(1L));

		mockMvc.perform(get("/mensagens/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nomeCliente").value("Maria"))
				.andExpect(jsonPath("$.emailCliente").value("maria@exemplo.com"));
	}

	@Test
	@DisplayName("GET /mensagens/{id} inexistente: 404")
	void buscarInexistenteRetorna404() throws Exception {
		when(mensagemService.buscar(99L)).thenThrow(new MensagemNaoEncontradaException(99L));

		mockMvc.perform(get("/mensagens/99"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Mensagem 99 não encontrada"));
	}

	@Test
	@DisplayName("GET /mensagens?status=...: 200 com a lista")
	void listarRetorna200() throws Exception {
		when(mensagemService.listar(StatusMensagem.PENDENTE)).thenReturn(List.of(mensagem(1L), mensagem(2L)));

		mockMvc.perform(get("/mensagens").param("status", "PENDENTE"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].id").value(1));
	}

	@Test
	@DisplayName("GET /mensagens com status que não existe: 400")
	void listarComStatusInvalidoRetorna400() throws Exception {
		mockMvc.perform(get("/mensagens").param("status", "INVENTADO"))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(mensagemService);
	}

	private static Mensagem mensagem(Long id) {
		Mensagem mensagem = new Mensagem("Maria", "maria@exemplo.com", "Fui cobrada duas vezes");
		ReflectionTestUtils.setField(mensagem, "id", id);
		return mensagem;
	}

}
