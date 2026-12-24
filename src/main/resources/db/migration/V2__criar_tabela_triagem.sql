CREATE TABLE triagem (
    id                BIGSERIAL     PRIMARY KEY,
    mensagem_id       BIGINT        NOT NULL,
    categoria         VARCHAR(30)   NOT NULL,
    prioridade        VARCHAR(10)   NOT NULL,
    assunto           VARCHAR(120)  NOT NULL,
    resposta_sugerida VARCHAR(2000) NOT NULL,
    criado_em         TIMESTAMPTZ   NOT NULL DEFAULT now(),

    CONSTRAINT fk_triagem_mensagem FOREIGN KEY (mensagem_id) REFERENCES mensagem (id),
    -- Cada mensagem tem no máximo uma triagem
    CONSTRAINT uk_triagem_mensagem UNIQUE (mensagem_id)
);
