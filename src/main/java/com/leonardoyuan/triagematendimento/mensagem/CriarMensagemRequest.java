package com.leonardoyuan.triagematendimento.mensagem;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CriarMensagemRequest(

		@Schema(example = "Maria Souza")
		@NotBlank(message = "é obrigatório")
		@Size(max = 120, message = "deve ter no máximo 120 caracteres")
		String nomeCliente,

		@Schema(example = "maria@exemplo.com")
		@NotBlank(message = "é obrigatório")
		@Email(message = "deve ser um e-mail válido")
		@Size(max = 254, message = "deve ter no máximo 254 caracteres")
		String emailCliente,

		@Schema(example = "Fui cobrada duas vezes na fatura deste mês.")
		@NotBlank(message = "é obrigatório")
		@Size(max = 2000, message = "deve ter no máximo 2000 caracteres")
		String texto
) {
}
