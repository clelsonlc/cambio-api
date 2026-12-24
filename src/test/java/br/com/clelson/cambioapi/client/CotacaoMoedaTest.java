package br.com.clelson.cambioapi.client;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CotacaoMoedaTest {
    @Test
    @DisplayName("Deve converter moeda estrangeira para moeda nacional usando compraME")
    void deveConverterParaMoedaNacional() {
        CotacaoMoeda cotacao = new CotacaoMoeda("USD", new BigDecimal("5.7000"), new BigDecimal("5.8000"));

        BigDecimal resultado = cotacao.converterParaMoedaNacional(new BigDecimal("1000.00"));

        assertEquals(0, new BigDecimal("5700.00").compareTo(resultado));
    }

    @Test
    @DisplayName("Deve converter moeda nacional para moeda estrangeira usando vendaME com escala e HALF_EVEN")
    void deveConverterParaMoedaEstrangeira() {
        CotacaoMoeda cotacao = new CotacaoMoeda("EUR", new BigDecimal("6.1000"), new BigDecimal("6.2000"));

        BigDecimal resultado = cotacao.converterParaMoedaEstrangeira(new BigDecimal("5615.88"), 2);

        assertEquals(new BigDecimal("905.79"), resultado);
    }

    @Test
    @DisplayName("Deve rejeitar moeda nula ou em branco")
    void deveRejeitarMoedaInvalida() {
        assertThrows(IllegalArgumentException.class,
                () -> new CotacaoMoeda("  ", new BigDecimal("5.70"), new BigDecimal("5.80")));
        assertThrows(IllegalArgumentException.class,
                () -> new CotacaoMoeda(null, new BigDecimal("5.70"), new BigDecimal("5.80")));
    }

    @Test
    @DisplayName("Deve rejeitar cotações nulas, zeradas ou negativas")
    void deveRejeitarCotacoesInvalidas() {
        assertThrows(NullPointerException.class,
                () -> new CotacaoMoeda("USD", null, new BigDecimal("5.80")));
        assertThrows(IllegalArgumentException.class,
                () -> new CotacaoMoeda("USD", BigDecimal.ZERO, new BigDecimal("5.80")));
        assertThrows(IllegalArgumentException.class,
                () -> new CotacaoMoeda("USD", new BigDecimal("5.70"), new BigDecimal("-1.00")));
    }
}