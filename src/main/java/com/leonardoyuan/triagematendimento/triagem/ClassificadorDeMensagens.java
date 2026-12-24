package com.leonardoyuan.triagematendimento.triagem;

/** Quem classifica as mensagens. Para trocar de IA, basta criar outra implementação. */
public interface ClassificadorDeMensagens {

	/** @throws ClassificacaoException se a IA falhar ou responder algo inválido */
	Classificacao classificar(String texto);

}
