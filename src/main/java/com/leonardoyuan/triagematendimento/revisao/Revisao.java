package com.leonardoyuan.triagematendimento.revisao;

import com.leonardoyuan.triagematendimento.triagem.Categoria;
import com.leonardoyuan.triagematendimento.triagem.Prioridade;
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
public class Revisao {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long mensagemId;

	private String atendente;

	@Enumerated(EnumType.STRING)
	private Categoria categoria;

	@Enumerated(EnumType.STRING)
	private Prioridade prioridade;

	private String resposta;

	@Enumerated(EnumType.STRING)
	private ResultadoRevisao resultado;

	@Column(updatable = false)
	private Instant criadoEm;

	public Revisao(Long mensagemId, String atendente, Categoria categoria, Prioridade prioridade,
			String resposta, ResultadoRevisao resultado) {
		this.mensagemId = mensagemId;
		this.atendente = atendente;
		this.categoria = categoria;
		this.prioridade = prioridade;
		this.resposta = resposta;
		this.resultado = resultado;
		this.criadoEm = Instant.now();
	}

}
