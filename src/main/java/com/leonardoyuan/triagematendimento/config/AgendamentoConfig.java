package com.leonardoyuan.triagematendimento.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Liga as tarefas agendadas. Os testes desligam, para nada rodar sozinho no meio deles. */
@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "triagem.automatica", havingValue = "true")
public class AgendamentoConfig {
}
