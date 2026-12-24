package com.leonardoyuan.triagematendimento.avaliacao;

import com.leonardoyuan.triagematendimento.triagem.Categoria;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

class GabaritoTest {

	@Test
	@DisplayName("O gabarito tem 50 mensagens completas, sem repetição e com todas as categorias")
	void gabaritoCompleto() throws IOException {
		assertThat(ItemDoGabarito.lerTodos())
				.hasSize(50)
				.doesNotHaveDuplicates()
				.allSatisfy(item -> {
					assertThat(item.categoria()).isNotNull();
					assertThat(item.prioridade()).isNotNull();
					assertThat(item.texto()).isNotBlank();
				})
				.extracting(ItemDoGabarito::categoria).contains(Categoria.values());
	}

}
