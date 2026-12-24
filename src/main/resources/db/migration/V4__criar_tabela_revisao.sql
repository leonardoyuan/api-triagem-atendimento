-- Decisão do atendente. A sugestão da IA continua na tabela triagem, para dar para comparar as duas
CREATE TABLE revisao (
    id          BIGSERIAL     PRIMARY KEY,
    mensagem_id BIGINT        NOT NULL,
    atendente   VARCHAR(120)  NOT NULL,
    categoria   VARCHAR(30)   NOT NULL,
    prioridade  VARCHAR(10)   NOT NULL,
    resposta    VARCHAR(2000) NOT NULL,
    resultado   VARCHAR(10)   NOT NULL,
    criado_em   TIMESTAMPTZ   NOT NULL DEFAULT now(),

    CONSTRAINT fk_revisao_mensagem FOREIGN KEY (mensagem_id) REFERENCES mensagem (id),
    CONSTRAINT uk_revisao_mensagem UNIQUE (mensagem_id)
);
