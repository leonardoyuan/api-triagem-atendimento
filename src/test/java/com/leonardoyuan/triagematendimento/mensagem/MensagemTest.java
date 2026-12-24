package com.leonardoyuan.triagematendimento.mensagem;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static java.time.temporal.ChronoUnit.SECONDS;

class MensagemTest {

	private static final Duration ESPERA = Duration.ofSeconds(30);

	private final Mensagem mensagem = new Mensagem("Maria", "maria@exemplo.com", "Oi");

	@Test
	@DisplayName("A espera dobra a cada falha: 30s, 1min, 2min, 4min")
	void esperaDobra() {
		for (int segundos : new int[] {30, 60, 120, 240}) {
			mensagem.registrarFalha(5, ESPERA);

			assertThat(mensagem.getStatus()).isEqualTo(StatusMensagem.PENDENTE);
			assertThat(mensagem.getProximaTentativaEm())
					.isCloseTo(Instant.now().plusSeconds(segundos), within(5, SECONDS));
		}

		mensagem.registrarFalha(5, ESPERA);

		assertThat(mensagem.getStatus()).isEqualTo(StatusMensagem.TRIAGEM_MANUAL);
	}

	@Test
	@DisplayName("Falha atrasada não desfaz uma triagem que já deu certo")
	void falhaNaoDesfazTriagem() {
		mensagem.marcarComoTriada();

		mensagem.registrarFalha(5, ESPERA);

		assertThat(mensagem.getStatus()).isEqualTo(StatusMensagem.TRIADA);
		assertThat(mensagem.getTentativas()).isZero();
	}

}
