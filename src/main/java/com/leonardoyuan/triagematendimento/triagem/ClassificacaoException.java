package com.leonardoyuan.triagematendimento.triagem;

public class ClassificacaoException extends RuntimeException {

	public ClassificacaoException(String motivo) {
		super(motivo);
	}

	public ClassificacaoException(String motivo, Throwable causa) {
		super(motivo, causa);
	}

}
