ALTER TABLE operacoes_cambio
    MODIFY COLUMN taxa_aplicada DECIMAL (12, 6) NOT NULL,
    ADD COLUMN tipo_operacao VARCHAR (20) NOT NULL DEFAULT 'VENDA' AFTER moeda_destino;
