package br.com.clelson.cambioapi.client;

import java.math.BigDecimal;

public record CotacaoMoeda(
        String moeda,
        BigDecimal compraME, // Taxa que a instituição paga pela moeda (usada quando o cliente VENDE moeda estrangeira)
        BigDecimal vendaME   // Taxa que a instituição cobra pela moeda (usada quando o cliente COMPRA moeda estrangeira)
) {}
