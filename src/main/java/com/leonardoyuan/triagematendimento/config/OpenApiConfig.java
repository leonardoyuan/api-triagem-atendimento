package com.leonardoyuan.triagematendimento.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

	@Bean
	OpenAPI openApi() {
		return new OpenAPI().info(new Info()
				.title("API Triagem de Atendimento")
				.version("v1")
				.description("Recebe mensagens de clientes para triagem do atendimento."));
	}

}
