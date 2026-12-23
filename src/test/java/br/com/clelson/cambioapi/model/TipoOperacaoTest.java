package br.com.clelson.cambioapi.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TipoOperacaoTest {

    @Test
    @DisplayName("Deve identificar VENDA quando o destino for BRL")
    void deveIdentificarVenda() {
        assertEquals(TipoOperacao.VENDA, TipoOperacao.identificar("USD", "BRL"));
        assertEquals(TipoOperacao.VENDA, TipoOperacao.identificar(" eur ", " brl "));
    }

    @Test
    @DisplayName("Deve identificar COMPRA quando a origem for BRL")
    void deveIdentificarCompra() {
        assertEquals(TipoOperacao.COMPRA, TipoOperacao.identificar("BRL", "USD"));
        assertEquals(TipoOperacao.COMPRA, TipoOperacao.identificar(" brl ", " eur "));
    }

    @Test
    @DisplayName("Deve identificar ARBITRAGEM quando ambas as moedas forem estrangeiras")
    void deveIdentificarArbitragem() {
        assertEquals(TipoOperacao.ARBITRAGEM, TipoOperacao.identificar("USD", "EUR"));
        assertEquals(TipoOperacao.ARBITRAGEM, TipoOperacao.identificar("GBP", "USD"));
    }

    @Test
    @DisplayName("Deve rejeitar conversão entre moedas nacionais (BRL -> BRL)")
    void deveRejeitarBrlParaBrl() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> TipoOperacao.identificar("BRL", "BRL")
        );
        assertEquals("Operação inválida: origem e destino não podem ser ambos moeda nacional (BRL).", ex.getMessage());
    }

    @Test
    @DisplayName("Deve rejeitar conversão entre moedas estrangeiras idênticas")
    void deveRejeitarMoedasIguais() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> TipoOperacao.identificar("USD", "USD")
        );
        assertEquals("A moeda de origem e destino não podem ser iguais: USD", ex.getMessage());
    }
}
