package com.leonardoyuan.triagematendimento.triagem;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("triagem")
public record TriagemProperties(int maxTentativas, Duration esperaInicial) {
}
