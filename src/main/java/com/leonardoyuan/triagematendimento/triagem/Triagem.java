package com.leonardoyuan.triagematendimento.triagem;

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

import java.time.Instant;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Triagem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long mensagemId;

	@Enumerated(EnumType.STRING)
	private Categoria categoria;

	@Enumerated(EnumType.STRING)
	private Prioridade prioridade;

	private String assunto;

	private String respostaSugerida;

	@Column(updatable = false)
	private Instant criadoEm;

	public Triagem(Long mensagemId, Classificacao classificacao) {
		this.mensagemId = mensagemId;
		this.categoria = classificacao.categoria();
		this.prioridade = classificacao.prioridade();
		this.assunto = classificacao.assunto();
		this.respostaSugerida = classificacao.respostaSugerida();
		this.criadoEm = Instant.now();
	}

}
