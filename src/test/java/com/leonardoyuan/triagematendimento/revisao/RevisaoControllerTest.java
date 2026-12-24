package com.leonardoyuan.triagematendimento.revisao;

import com.leonardoyuan.triagematendimento.mensagem.StatusInvalidoException;
import com.leonardoyuan.triagematendimento.triagem.Categoria;
import com.leonardoyuan.triagematendimento.triagem.Prioridade;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RevisaoController.class)
class RevisaoControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private RevisaoService revisaoService;

	@Test
	@DisplayName("POST só com o atendente: 201 com a revisão")
	void aprovarRetorna201() throws Exception {
		when(revisaoService.revisar(1L, new RevisarMensagemRequest("Carla", null, null, null)))
				.thenReturn(new Revisao(1L, "Carla", Categoria.COBRANCA, Prioridade.ALTA, "Olá!",
						ResultadoRevisao.APROVADA));

		revisar("{\"atendente\": \"Carla\"}")
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.mensagemId").value(1))
				.andExpect(jsonPath("$.atendente").value("Carla"))
				.andExpect(jsonPath("$.resposta").value("Olá!"))
				.andExpect(jsonPath("$.resultado").value("APROVADA"));
	}

	@Test
	@DisplayName("POST sem atendente e com resposta em branco: 400, sem chamar o service")
	void dadosInvalidosRetorna400() throws Exception {
		revisar("{\"resposta\": \"  \"}")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.erros.atendente").value("é obrigatório"))
				.andExpect(jsonPath("$.erros.resposta").value("não pode ser vazia"));

		verifyNoInteractions(revisaoService);
	}

	@Test
	@DisplayName("POST faltando campos numa triagem manual: 400 dizendo quais")
	void manualIncompletaRetorna400() throws Exception {
		when(revisaoService.revisar(eq(1L), any()))
				.thenThrow(new RevisaoIncompletaException(Map.of("categoria", "é obrigatório")));

		revisar("{\"atendente\": \"Carla\"}")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.erros.categoria").value("é obrigatório"));
	}

	@Test
	@DisplayName("POST em mensagem já revisada: 409")
	void jaRevisadaRetorna409() throws Exception {
		when(revisaoService.revisar(eq(1L), any()))
				.thenThrow(new StatusInvalidoException("A mensagem 1 já foi revisada"));

		revisar("{\"atendente\": \"Carla\"}")
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value("A mensagem 1 já foi revisada"));
	}

	@Test
	@DisplayName("GET de mensagem sem revisão: 404")
	void semRevisaoRetorna404() throws Exception {
		when(revisaoService.buscar(1L)).thenThrow(new RevisaoNaoEncontradaException(1L));

		mockMvc.perform(get("/mensagens/1/revisao"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("A mensagem 1 ainda não foi revisada"));
	}

	private ResultActions revisar(String json) throws Exception {
		return mockMvc.perform(post("/mensagens/1/revisao").contentType(MediaType.APPLICATION_JSON).content(json));
	}

}
