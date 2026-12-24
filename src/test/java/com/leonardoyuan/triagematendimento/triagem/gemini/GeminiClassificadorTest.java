package com.leonardoyuan.triagematendimento.triagem.gemini;

import com.leonardoyuan.triagematendimento.triagem.Categoria;
import com.leonardoyuan.triagematendimento.triagem.Classificacao;
import com.leonardoyuan.triagematendimento.triagem.ClassificacaoException;
import com.leonardoyuan.triagematendimento.triagem.Prioridade;
import jakarta.validation.Validation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/** Usa um Gemini de mentira: não gasta cota e deixa simular respostas ruins. */
class GeminiClassificadorTest {

	private static final String TEXTO = "Fui cobrada duas vezes";
	private static final String CLASSIFICACAO_VALIDA = """
			{"categoria": "COBRANCA", "prioridade": "ALTA", "assunto": "Cobrança duplicada", "respostaSugerida": "Olá!"}
			""";

	private final JsonMapper jsonMapper = JsonMapper.builder().build();
	private final RestClient.Builder restClientBuilder = RestClient.builder().baseUrl("http://gemini");
	private final MockRestServiceServer gemini = MockRestServiceServer.bindTo(restClientBuilder).build();

	@Test
	@DisplayName("Envia a mensagem no formato combinado e lê a classificação")
	void classifica() {
		gemini.expect(requestTo("http://gemini/v1beta/interactions"))
				.andExpect(header("x-goog-api-key", "chave-teste"))
				.andExpect(jsonPath("$.model").value("modelo-teste"))
				.andExpect(jsonPath("$.input").value(TEXTO))
				.andExpect(jsonPath("$.store").value(false))
				.andExpect(jsonPath("$.response_format.schema.properties.categoria.enum[0]").value("COBRANCA"))
				.andRespond(withSuccess(respostaDoGemini("completed", CLASSIFICACAO_VALIDA), MediaType.APPLICATION_JSON));

		Classificacao classificacao = classificador("chave-teste").classificar(TEXTO);

		assertThat(classificacao).isEqualTo(
				new Classificacao(Categoria.COBRANCA, Prioridade.ALTA, "Cobrança duplicada", "Olá!"));
		gemini.verify();
	}

	@ParameterizedTest
	@DisplayName("Resposta inválida da IA é recusada")
	@ValueSource(strings = {
			"isso não é JSON",
			"",
			"null",
			"{\"categoria\": \"INVENTADA\", \"prioridade\": \"ALTA\", \"assunto\": \"a\", \"respostaSugerida\": \"b\"}",
			"{\"prioridade\": \"ALTA\", \"assunto\": \"a\", \"respostaSugerida\": \"b\"}",
			"{\"categoria\": \"ACESSO\", \"prioridade\": \"ALTA\", \"assunto\": \" \", \"respostaSugerida\": \"b\"}"
	})
	void recusaRespostaInvalida(String respostaDaIa) {
		gemini.expect(requestTo("http://gemini/v1beta/interactions"))
				.andRespond(withSuccess(respostaDoGemini("completed", respostaDaIa), MediaType.APPLICATION_JSON));

		assertThatThrownBy(() -> classificador("chave-teste").classificar(TEXTO))
				.isInstanceOf(ClassificacaoException.class);
	}

	@Test
	@DisplayName("Resposta cortada no meio é recusada")
	void recusaRespostaIncompleta() {
		gemini.expect(requestTo("http://gemini/v1beta/interactions"))
				.andRespond(withSuccess(respostaDoGemini("incomplete", CLASSIFICACAO_VALIDA), MediaType.APPLICATION_JSON));

		assertThatThrownBy(() -> classificador("chave-teste").classificar(TEXTO))
				.isInstanceOf(ClassificacaoException.class);
	}

	@ParameterizedTest
	@DisplayName("Erro HTTP do Gemini vira ClassificacaoException")
	@ValueSource(ints = {400, 403, 429, 500, 503})
	void trataErroHttp(int status) {
		gemini.expect(requestTo("http://gemini/v1beta/interactions"))
				.andRespond(withStatus(HttpStatus.valueOf(status)));

		assertThatThrownBy(() -> classificador("chave-teste").classificar(TEXTO))
				.isInstanceOf(ClassificacaoException.class);
	}

	@Test
	@DisplayName("Sem chave configurada, nem chama o Gemini")
	void semChave() {
		assertThatThrownBy(() -> classificador("").classificar(TEXTO))
				.isInstanceOf(ClassificacaoException.class)
				.hasMessageContaining("GEMINI_API_KEY");
	}

	private GeminiClassificador classificador(String chave) {
		return new GeminiClassificador(
				restClientBuilder.build(),
				new GeminiProperties("http://gemini", chave, "modelo-teste"),
				jsonMapper,
				Validation.buildDefaultValidatorFactory().getValidator());
	}

	/** Mesmo formato da API real: um passo de raciocínio e depois a resposta final. */
	private String respostaDoGemini(String status, String texto) {
		return jsonMapper.writeValueAsString(Map.of(
				"id", "v1_teste",
				"status", status,
				"steps", List.of(
						Map.of("type", "thought", "signature", "abc"),
						Map.of("type", "model_output",
								"content", List.of(Map.of("type", "text", "text", texto))))));
	}

}
