package com.leonardoyuan.triagematendimento.avaliacao;

import com.leonardoyuan.triagematendimento.triagem.Classificacao;
import com.leonardoyuan.triagematendimento.triagem.ClassificacaoException;
import com.leonardoyuan.triagematendimento.triagem.ClassificadorDeMensagens;
import com.leonardoyuan.triagematendimento.triagem.gemini.GeminiClassificador;
import com.leonardoyuan.triagematendimento.triagem.gemini.GeminiConfig;
import com.leonardoyuan.triagematendimento.triagem.gemini.GeminiProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Mede quantas mensagens do gabarito a IA classifica certo, usando o Gemini de verdade.
 * O nome não termina em "Test" de propósito: assim não roda na esteira nem gasta a cota sem querer.
 * <p>
 * Para rodar: ./mvnw test -Dtest=AvaliacaoIa
 */
@SpringBootTest(classes = {GeminiConfig.class, GeminiClassificador.class},
		webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ImportAutoConfiguration({JacksonAutoConfiguration.class, ValidationAutoConfiguration.class})
class AvaliacaoIa {

	private static final int TENTATIVAS = 4;
	private static final int MAXIMO_SEM_RESPOSTA_SEGUIDAS = 3;

	/** Segundos entre uma chamada e outra, para respeitar o limite por minuto do plano gratuito. */
	private static final int PAUSA = Integer.getInteger("pausa", 5);

	@Autowired
	private ClassificadorDeMensagens classificador;

	@Autowired
	private GeminiProperties properties;

	@Test
	void avaliar() throws Exception {
		assertThat(properties.apiKey()).as("coloque a GEMINI_API_KEY no arquivo .env").isNotBlank();
		List<ItemDoGabarito> gabarito = ItemDoGabarito.lerTodos();
		Relatorio relatorio = new Relatorio();
		int semRespostaSeguidas = 0;

		for (int i = 0; i < gabarito.size() && semRespostaSeguidas < MAXIMO_SEM_RESPOSTA_SEGUIDAS; i++) {
			ItemDoGabarito item = gabarito.get(i);
			Optional<Classificacao> classificacao = classificar(item.texto());
			if (classificacao.isPresent()) {
				relatorio.respondeu(item, classificacao.get());
				semRespostaSeguidas = 0;
			} else {
				relatorio.naoRespondeu(item);
				semRespostaSeguidas++;
			}
			System.out.printf("%d de %d%n", i + 1, gabarito.size());
			esperar(PAUSA);
		}

		String resultado = relatorio.montar(properties.modelo());
		Files.writeString(Path.of("target", "avaliacao.txt"), resultado);
		System.out.println(System.lineSeparator() + resultado);
		assertThat(semRespostaSeguidas)
				.as("parou no meio: a IA não respondeu %d mensagens seguidas", semRespostaSeguidas)
				.isLessThan(MAXIMO_SEM_RESPOSTA_SEGUIDAS);
	}

	/** Se a IA estiver ocupada, espera cada vez mais e tenta de novo. */
	private Optional<Classificacao> classificar(String texto) throws InterruptedException {
		for (int tentativa = 1; tentativa <= TENTATIVAS; tentativa++) {
			try {
				return Optional.of(classificador.classificar(texto));
			} catch (ClassificacaoException ex) {
				System.out.printf("Tentativa %d falhou: %s%n", tentativa, ex.getMessage());
				if (tentativa < TENTATIVAS) {
					esperar(PAUSA * 2 * tentativa);
				}
			}
		}
		return Optional.empty();
	}

	private static void esperar(int segundos) throws InterruptedException {
		Thread.sleep(segundos * 1000L);
	}

}
