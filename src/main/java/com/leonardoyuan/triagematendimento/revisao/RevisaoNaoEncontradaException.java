package com.leonardoyuan.triagematendimento.revisao;

public class RevisaoNaoEncontradaException extends RuntimeException {

	public RevisaoNaoEncontradaException(Long mensagemId) {
		super("A mensagem %d ainda não foi revisada".formatted(mensagemId));
	}

}
