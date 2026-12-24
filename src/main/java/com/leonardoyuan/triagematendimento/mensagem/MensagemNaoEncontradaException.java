package com.leonardoyuan.triagematendimento.mensagem;

public class MensagemNaoEncontradaException extends RuntimeException {

	public MensagemNaoEncontradaException(Long mensagemId) {
		super("Mensagem %d não encontrada".formatted(mensagemId));
	}

}
