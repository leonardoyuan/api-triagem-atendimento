package com.leonardoyuan.triagematendimento;

import org.springframework.boot.SpringApplication;

public class TestTriagemAtendimentoApplication {

	public static void main(String[] args) {
		SpringApplication.from(TriagemAtendimentoApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
