package com.leonardoyuan.triagematendimento.triagem;

public class TriagemNaoEncontradaException extends RuntimeException {

	public TriagemNaoEncontradaException(Long mensagemId) {
		super("A mensagem %d ainda não tem triagem".formatted(mensagemId));
	}

}
