package com.leonardoyuan.triagematendimento.mensagem;

import java.time.Instant;

public record MensagemResponse(Long id, String nomeCliente, String emailCliente, String texto, Instant criadoEm) {

	public static MensagemResponse de(Mensagem mensagem) {
		return new MensagemResponse(
				mensagem.getId(),
				mensagem.getNomeCliente(),
				mensagem.getEmailCliente(),
				mensagem.getTexto(),
				mensagem.getCriadoEm());
	}

}
