package com.leonardoyuan.triagematendimento.mensagem;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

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

	@Column(updatable = false)
	private Instant criadoEm;

	public Mensagem(String nomeCliente, String emailCliente, String texto) {
		this.nomeCliente = nomeCliente;
		this.emailCliente = emailCliente;
		this.texto = texto;
		this.criadoEm = Instant.now();
	}

}
