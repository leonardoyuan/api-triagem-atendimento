package com.leonardoyuan.triagematendimento.revisao;

import com.leonardoyuan.triagematendimento.triagem.Categoria;
import com.leonardoyuan.triagematendimento.triagem.Prioridade;

import java.time.Instant;

public record RevisaoResponse(
		Long mensagemId,
		String atendente,
		Categoria categoria,
		Prioridade prioridade,
		String resposta,
		ResultadoRevisao resultado,
		Instant criadoEm
) {

	public static RevisaoResponse de(Revisao revisao) {
		return new RevisaoResponse(
				revisao.getMensagemId(),
				revisao.getAtendente(),
				revisao.getCategoria(),
				revisao.getPrioridade(),
				revisao.getResposta(),
				revisao.getResultado(),
				revisao.getCriadoEm());
	}

}
