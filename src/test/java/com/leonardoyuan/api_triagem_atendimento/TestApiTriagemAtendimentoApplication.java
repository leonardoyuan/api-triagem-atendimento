package com.leonardoyuan.api_triagem_atendimento;

import org.springframework.boot.SpringApplication;

public class TestApiTriagemAtendimentoApplication {

	public static void main(String[] args) {
		SpringApplication.from(ApiTriagemAtendimentoApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
