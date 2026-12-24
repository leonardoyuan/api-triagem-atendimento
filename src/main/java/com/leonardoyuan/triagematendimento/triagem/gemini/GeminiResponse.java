package com.leonardoyuan.triagematendimento.triagem.gemini;

import java.util.List;
import java.util.stream.Collectors;

/** Só os campos da resposta do Gemini que a gente usa. */
record GeminiResponse(String status, List<Passo> steps) {

	record Passo(String type, List<Conteudo> content) {
	}

	record Conteudo(String type, String text) {
	}

	boolean completa() {
		return "completed".equals(status) && steps != null;
	}

	/** Junta o texto da resposta final, ignorando os passos de raciocínio do modelo. */
	String texto() {
		return steps.stream()
				.filter(passo -> "model_output".equals(passo.type()) && passo.content() != null)
				.flatMap(passo -> passo.content().stream())
				.filter(conteudo -> "text".equals(conteudo.type()))
				.map(Conteudo::text)
				.collect(Collectors.joining());
	}

}
