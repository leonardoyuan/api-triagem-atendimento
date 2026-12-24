package com.leonardoyuan.triagematendimento.triagem.gemini;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("gemini")
public record GeminiProperties(String url, String apiKey, String modelo) {
}
