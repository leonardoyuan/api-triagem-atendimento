package com.leonardoyuan.triagematendimento.mensagem;

public enum StatusMensagem {
	/** Esperando a IA classificar. */
	PENDENTE,
	/** Classificada pela IA. */
	TRIADA,
	/** A IA falhou várias vezes: uma pessoa precisa olhar. */
	TRIAGEM_MANUAL
}
