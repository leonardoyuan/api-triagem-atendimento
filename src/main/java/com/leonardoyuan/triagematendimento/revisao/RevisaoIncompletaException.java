package com.leonardoyuan.triagematendimento.revisao;

import lombok.Getter;

import java.util.Map;

/** Sem sugestão da IA, o atendente precisa preencher tudo. */
@Getter
public class RevisaoIncompletaException extends RuntimeException {

	private final Map<String, String> erros;

	public RevisaoIncompletaException(Map<String, String> erros) {
		super("A IA não classificou esta mensagem, então todos os campos são obrigatórios");
		this.erros = erros;
	}

}
