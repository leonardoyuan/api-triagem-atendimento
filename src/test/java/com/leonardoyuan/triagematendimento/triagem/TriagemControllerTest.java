package com.leonardoyuan.triagematendimento.triagem;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TriagemController.class)
class TriagemControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private TriagemService triagemService;

	@Test
	@DisplayName("POST /mensagens/{id}/triagem: 200 com a classificação")
	void triarRetorna200() throws Exception {
		when(triagemService.triar(1L)).thenReturn(new Triagem(1L,
				new Classificacao(Categoria.COBRANCA, Prioridade.ALTA, "Cobrança duplicada", "Olá!")));

		mockMvc.perform(post("/mensagens/1/triagem"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.mensagemId").value(1))
				.andExpect(jsonPath("$.categoria").value("COBRANCA"))
				.andExpect(jsonPath("$.prioridade").value("ALTA"))
				.andExpect(jsonPath("$.respostaSugerida").value("Olá!"));
	}

	@Test
	@DisplayName("POST com a IA fora do ar: 503 sem mostrar o motivo interno")
	void iaForaDoArRetorna503() throws Exception {
		when(triagemService.triar(1L)).thenThrow(new ClassificacaoException("GEMINI_API_KEY não configurada"));

		mockMvc.perform(post("/mensagens/1/triagem"))
				.andExpect(status().isServiceUnavailable())
				.andExpect(jsonPath("$.title").value("Triagem indisponível"))
				.andExpect(jsonPath("$.detail").value(
						"Não foi possível classificar a mensagem agora. Ela continua salva, tente de novo mais tarde."));
	}

	@Test
	@DisplayName("GET de mensagem sem triagem: 404")
	void semTriagemRetorna404() throws Exception {
		when(triagemService.buscar(1L)).thenThrow(new TriagemNaoEncontradaException(1L));

		mockMvc.perform(get("/mensagens/1/triagem"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("A mensagem 1 ainda não tem triagem"));
	}

}
