package br.com.clelson.cambioapi.model;

import java.util.Locale;

public enum TipoOperacao {
    VENDA,      // Estrangeira -> BRL
    COMPRA,     // BRL -> Estrangeira
    ARBITRAGEM; // Estrangeira -> BRL -> Estrangeira

    private static final String MOEDA_NACIONAL = "BRL";

    public static TipoOperacao identificar(String moedaOrigem, String moedaDestino) {
        if (moedaOrigem == null || moedaDestino == null)
            throw new IllegalArgumentException("As moedas de origem e destino são obrigatórias.");

        moedaOrigem = moedaOrigem.trim().toUpperCase(Locale.ROOT);
        moedaDestino = moedaDestino.trim().toUpperCase(Locale.ROOT);

        if (MOEDA_NACIONAL.equals(moedaOrigem) && MOEDA_NACIONAL.equals(moedaDestino))
            throw new IllegalArgumentException("Operação inválida: origem e destino não podem ser ambos moeda nacional (BRL).");
        if (moedaOrigem.equals(moedaDestino))
            throw new IllegalArgumentException("A moeda de origem e destino não podem ser iguais: " + moedaOrigem);
        if (MOEDA_NACIONAL.equals(moedaDestino))
            return VENDA;
        if (MOEDA_NACIONAL.equals(moedaOrigem))
            return COMPRA;
        return ARBITRAGEM;
    }
}
