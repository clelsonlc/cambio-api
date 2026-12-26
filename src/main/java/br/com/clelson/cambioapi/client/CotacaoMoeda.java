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
    if (moeda == null || moeda.isBlank()) {
      throw new IllegalArgumentException("O código da moeda é obrigatório.");
    }
    Objects.requireNonNull(compraME, "A cotação de compra não pode ser nula.");
    Objects.requireNonNull(vendaME, "A cotação de venda não pode ser nula.");
    if (compraME.compareTo(BigDecimal.ZERO) <= 0 || vendaME.compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException("As cotações de compra e venda devem ser maiores que zero.");
    }
    if (vendaME.compareTo(compraME) < 0) {
      throw new IllegalArgumentException("A cotação de venda (ask) não pode ser menor que a de compra (bid).");
    }

    moeda = moeda.trim().toUpperCase();
  }

  public BigDecimal bid() {
    return compraME;
  }

  public BigDecimal ask() {
    return vendaME;
  }

  public BigDecimal spread() {
    return vendaME.subtract(compraME);
  }

  public BigDecimal converterParaMoedaNacional(BigDecimal valorME) {
    Objects.requireNonNull(valorME, "O valor em moeda estrangeira não pode ser nulo.");
    if (valorME.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException("O valor não pode ser negativo.");
    }
    return valorME.multiply(compraME);
  }

  public BigDecimal converterParaMoedaEstrangeira(BigDecimal valorMN, int escala) {
    Objects.requireNonNull(valorMN, "O valor em moeda nacional não pode ser nulo.");
    if (valorMN.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException("O valor não pode ser negativo.");
    }
    return valorMN.divide(vendaME, escala, RoundingMode.HALF_EVEN);
  }
}