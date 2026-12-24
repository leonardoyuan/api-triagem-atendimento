ALTER TABLE mensagem
    ADD COLUMN status               VARCHAR(20) NOT NULL DEFAULT 'PENDENTE',
    ADD COLUMN tentativas           INTEGER     NOT NULL DEFAULT 0,
    ADD COLUMN proxima_tentativa_em TIMESTAMPTZ NOT NULL DEFAULT now();

-- Mensagens que já tinham triagem antes desta mudança
UPDATE mensagem SET status = 'TRIADA' WHERE id IN (SELECT mensagem_id FROM triagem);

CREATE INDEX idx_mensagem_status ON mensagem (status, proxima_tentativa_em);
