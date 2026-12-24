package com.leonardoyuan.triagematendimento.mensagem;

public enum StatusMensagem {
	/** Esperando a IA classificar. */
	PENDENTE,
	/** Classificada pela IA, esperando a revisão de um atendente. */
	TRIADA,
	/** A IA falhou várias vezes: um atendente precisa classificar. */
	TRIAGEM_MANUAL,
	/** Um atendente já decidiu a classificação e a resposta. */
	REVISADA
}
