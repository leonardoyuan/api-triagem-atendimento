package com.leonardoyuan.triagematendimento.triagem;

import java.time.Instant;

public record TriagemResponse(
		Long mensagemId,
		Categoria categoria,
		Prioridade prioridade,
		String assunto,
		String respostaSugerida,
		Instant criadoEm
) {

	public static TriagemResponse de(Triagem triagem) {
		return new TriagemResponse(
				triagem.getMensagemId(),
				triagem.getCategoria(),
				triagem.getPrioridade(),
				triagem.getAssunto(),
				triagem.getRespostaSugerida(),
				triagem.getCriadoEm());
	}

}
