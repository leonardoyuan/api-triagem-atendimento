package com.leonardoyuan.triagematendimento.avaliacao;

import com.leonardoyuan.triagematendimento.triagem.Categoria;
import com.leonardoyuan.triagematendimento.triagem.Classificacao;
import com.leonardoyuan.triagematendimento.triagem.Prioridade;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RelatorioTest {

	private final Relatorio relatorio = new Relatorio();

	@Test
	@DisplayName("Conta os acertos, lista os erros e deixa fora da nota o que ficou sem resposta")
	void montaNota() {
		relatorio.respondeu(item("tudo certo"), ia(Categoria.ACESSO, Prioridade.ALTA));
		relatorio.respondeu(item("errou a prioridade"), ia(Categoria.ACESSO, Prioridade.BAIXA));
		relatorio.respondeu(item("errou tudo"), ia(Categoria.OUTROS, Prioridade.BAIXA));
		relatorio.naoRespondeu(item("sem resposta"));

		assertThat(relatorio.montar("modelo-teste"))
				.contains("Categoria:  2 de 3 (67%)", "Prioridade: 1 de 3 (33%)", "As duas:    1 de 3 (33%)")
				.contains("Sem resposta da IA (fora da nota): 1")
				.contains("certo: ACESSO/ALTA | IA: OUTROS/BAIXA")
				.contains("errou a prioridade")
				.doesNotContain("tudo certo");
	}

	private static ItemDoGabarito item(String texto) {
		return new ItemDoGabarito(Categoria.ACESSO, Prioridade.ALTA, texto);
	}

	private static Classificacao ia(Categoria categoria, Prioridade prioridade) {
		return new Classificacao(categoria, prioridade, "Assunto", "Resposta");
	}

}
