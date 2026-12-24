package br.com.clelson.cambioapi.client;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record CotacaoMoeda(
        String moeda,
        BigDecimal compraME, // Taxa que a instituição paga pela moeda (cliente VENDE ME)
        BigDecimal vendaME   // Taxa que a instituição cobra pela moeda (cliente COMPRA ME)
) {
    public CotacaoMoeda {
        if (moeda == null || moeda.isBlank())
            throw new IllegalArgumentException("O código da moeda é obrigatório.");
        Objects.requireNonNull(compraME, "A cotação de compra não pode ser nula.");
        Objects.requireNonNull(vendaME, "A cotação de venda não pode ser nula.");
        if (compraME.compareTo(BigDecimal.ZERO) <= 0 || vendaME.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("As cotações de compra e venda devem ser maiores que zero.");
    }

    public BigDecimal converterParaMoedaNacional(BigDecimal valorME) {
        return valorME.multiply(compraME);
    }

    public BigDecimal converterParaMoedaEstrangeira(BigDecimal valorMN, int escala) {
        return valorMN.divide(vendaME, escala, RoundingMode.HALF_EVEN);
    }
}