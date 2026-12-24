package com.leonardoyuan.triagematendimento;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Sobe a aplicação com um Postgres real, sem a triagem automática e sem chave: nunca chama o Gemini de verdade. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(properties = {"triagem.automatica=false", "gemini.api-key="})
@Import(TestcontainersConfiguration.class)
public @interface TesteDeIntegracao {
}
