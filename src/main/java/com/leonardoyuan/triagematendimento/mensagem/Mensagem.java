package com.leonardoyuan.triagematendimento.mensagem;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Duration;
import java.time.Instant;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Mensagem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String nomeCliente;

	private String emailCliente;

	private String texto;

	@Enumerated(EnumType.STRING)
	private StatusMensagem status;

	private int tentativas;

	private Instant proximaTentativaEm;

	@Column(updatable = false)
	private Instant criadoEm;

	public Mensagem(String nomeCliente, String emailCliente, String texto) {
		this.nomeCliente = nomeCliente;
		this.emailCliente = emailCliente;
		this.texto = texto;
		this.status = StatusMensagem.PENDENTE;
		this.criadoEm = Instant.now();
		this.proximaTentativaEm = this.criadoEm;
	}

	void marcarComoTriada() {
		this.status = StatusMensagem.TRIADA;
	}

	/** Cada falha dobra a espera até a próxima tentativa. Na última, desiste e passa para uma pessoa. */
	void registrarFalha(int maxTentativas, Duration esperaInicial) {
		if (status != StatusMensagem.PENDENTE) {
			return;
		}
		tentativas++;
		if (tentativas >= maxTentativas) {
			status = StatusMensagem.TRIAGEM_MANUAL;
			return;
		}
		long multiplicador = 1L << (tentativas - 1); // 1, 2, 4, 8...
		proximaTentativaEm = Instant.now().plus(esperaInicial.multipliedBy(multiplicador));
	}

}
