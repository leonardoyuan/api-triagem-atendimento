package com.leonardoyuan.triagematendimento.avaliacao;

import com.leonardoyuan.triagematendimento.triagem.Categoria;
import com.leonardoyuan.triagematendimento.triagem.Classificacao;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/** Compara as respostas da IA com o gabarito e monta a nota. */
class Relatorio {

	private record Resposta(ItemDoGabarito certo, Classificacao daIa) {

		boolean acertouCategoria() {
			return certo.categoria() == daIa.categoria();
		}

		boolean acertouPrioridade() {
			return certo.prioridade() == daIa.prioridade();
		}

		boolean acertouTudo() {
			return acertouCategoria() && acertouPrioridade();
		}
	}

	private final List<Resposta> respostas = new ArrayList<>();
	private final List<ItemDoGabarito> semResposta = new ArrayList<>();

	void respondeu(ItemDoGabarito certo, Classificacao daIa) {
		respostas.add(new Resposta(certo, daIa));
	}

	void naoRespondeu(ItemDoGabarito item) {
		semResposta.add(item);
	}

	String montar(String modelo) {
		StringBuilder texto = new StringBuilder("Avaliação da IA (%s)%n%n".formatted(modelo));
		texto.append("Categoria:  %s%n".formatted(nota(respostas, Resposta::acertouCategoria)));
		texto.append("Prioridade: %s%n".formatted(nota(respostas, Resposta::acertouPrioridade)));
		texto.append("As duas:    %s%n".formatted(nota(respostas, Resposta::acertouTudo)));
		if (!semResposta.isEmpty()) {
			texto.append("Sem resposta da IA (fora da nota): %d%n".formatted(semResposta.size()));
		}

		texto.append("%nAcertos de categoria, por categoria:%n".formatted());
		for (Categoria categoria : Categoria.values()) {
			List<Resposta> daCategoria = respostas.stream()
					.filter(resposta -> resposta.certo().categoria() == categoria).toList();
			texto.append("  %-16s %s%n".formatted(categoria, nota(daCategoria, Resposta::acertouCategoria)));
		}

		texto.append("%nErros:%n".formatted());
		respostas.stream().filter(Predicate.not(Resposta::acertouTudo)).forEach(erro ->
				texto.append("  \"%s\"%n    certo: %s/%s | IA: %s/%s%n".formatted(erro.certo().texto(),
						erro.certo().categoria(), erro.certo().prioridade(),
						erro.daIa().categoria(), erro.daIa().prioridade())));
		return texto.toString();
	}

	private static String nota(List<Resposta> respostas, Predicate<Resposta> acertou) {
		long acertos = respostas.stream().filter(acertou).count();
		long porcentagem = respostas.isEmpty() ? 0 : Math.round(100.0 * acertos / respostas.size());
		return "%d de %d (%d%%)".formatted(acertos, respostas.size(), porcentagem);
	}

}
