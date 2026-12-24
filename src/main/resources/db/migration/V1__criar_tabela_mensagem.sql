CREATE TABLE mensagem (
    id            BIGSERIAL     PRIMARY KEY,
    nome_cliente  VARCHAR(120)  NOT NULL,
    email_cliente VARCHAR(254)  NOT NULL,
    texto         VARCHAR(2000) NOT NULL,
    criado_em     TIMESTAMPTZ   NOT NULL DEFAULT now()
);
