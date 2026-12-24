package com.leonardoyuan.triagematendimento.mensagem;

/** O status atual da mensagem não permite o que foi pedido. */
public class StatusInvalidoException extends RuntimeException {

	public StatusInvalidoException(String motivo) {
		super(motivo);
	}

}
