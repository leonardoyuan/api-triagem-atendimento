package com.leonardoyuan.triagematendimento.triagem;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** O que a IA responde sobre uma mensagem. As regras são conferidas antes de salvar. */
public record Classificacao(
		@NotNull Categoria categoria,
		@NotNull Prioridade prioridade,
		@NotBlank @Size(max = 120) String assunto,
		@NotBlank @Size(max = 2000) String respostaSugerida
) {
}
