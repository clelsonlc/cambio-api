CREATE TABLE operacoes_cambio (
                                  id BIGINT NOT NULL AUTO_INCREMENT,
                                  moeda_origem VARCHAR(3) NOT NULL,
                                  moeda_destino VARCHAR(3) NOT NULL,
                                  valor_original DECIMAL(15, 2) NOT NULL,
                                  taxa_aplicada DECIMAL(10, 4) NOT NULL,
                                  iof_calculado DECIMAL(15, 2) NOT NULL,
                                  valor_final DECIMAL(15, 2) NOT NULL,
                                  data_hora_operacao DATETIME(6) NOT NULL,
                                  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
