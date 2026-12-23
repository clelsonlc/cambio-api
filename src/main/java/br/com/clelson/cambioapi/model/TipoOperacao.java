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

        String origem = moedaOrigem.trim().toUpperCase(Locale.ROOT);
        String destino = moedaDestino.trim().toUpperCase(Locale.ROOT);

        if (MOEDA_NACIONAL.equals(origem) && MOEDA_NACIONAL.equals(destino))
            throw new IllegalArgumentException("Operação inválida: origem e destino não podem ser ambos moeda nacional (BRL).");
        if (origem.equals(destino))
            throw new IllegalArgumentException("A moeda de origem e destino não podem ser iguais: " + origem);
        if (MOEDA_NACIONAL.equals(destino))
            return VENDA;
        if (MOEDA_NACIONAL.equals(origem))
            return COMPRA;
        return ARBITRAGEM;
    }
}
