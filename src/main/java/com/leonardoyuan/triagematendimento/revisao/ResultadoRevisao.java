package com.leonardoyuan.triagematendimento.revisao;

public enum ResultadoRevisao {
	/** O atendente aceitou a sugestão da IA sem mudar nada. */
	APROVADA,
	/** O atendente mudou alguma coisa da sugestão. */
	CORRIGIDA,
	/** Não tinha sugestão da IA: o atendente classificou do zero. */
	MANUAL
}
