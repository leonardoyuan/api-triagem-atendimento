package com.leonardoyuan.triagematendimento.revisao;

import com.leonardoyuan.triagematendimento.triagem.Categoria;
import com.leonardoyuan.triagematendimento.triagem.Prioridade;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Só o atendente é obrigatório. O que não for enviado fica como a IA sugeriu. */
public record RevisarMensagemRequest(

		@Schema(example = "Carla")
		@NotBlank(message = "é obrigatório")
		@Size(max = 120, message = "deve ter no máximo 120 caracteres")
		String atendente,

		@Schema(example = "COBRANCA")
		Categoria categoria,

		@Schema(example = "ALTA")
		Prioridade prioridade,

		@Schema(example = "Olá! Vamos verificar a cobrança e já te retornamos.")
		@Pattern(regexp = "(?s).*\\S.*", message = "não pode ser vazia")
		@Size(max = 2000, message = "deve ter no máximo 2000 caracteres")
		String resposta
) {
}
