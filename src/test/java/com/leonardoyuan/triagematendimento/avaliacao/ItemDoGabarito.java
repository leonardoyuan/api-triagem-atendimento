package com.leonardoyuan.triagematendimento.avaliacao;

import com.leonardoyuan.triagematendimento.triagem.Categoria;
import com.leonardoyuan.triagematendimento.triagem.Prioridade;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/** Uma mensagem de teste com a classificação certa, conferida por uma pessoa. */
record ItemDoGabarito(Categoria categoria, Prioridade prioridade, String texto) {

	static List<ItemDoGabarito> lerTodos() throws IOException {
		try (InputStream arquivo = ItemDoGabarito.class.getResourceAsStream("/avaliacao/gabarito.json")) {
			return List.of(JsonMapper.builder().build().readValue(arquivo, ItemDoGabarito[].class));
		}
	}

}
