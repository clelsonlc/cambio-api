package br.com.clelson.cambioapi.model;

public enum TipoOperacao {
    VENDA,      // Estrangeira -> BRL
    COMPRA,     // BRL -> Estrangeira
    ARBITRAGEM  // Estrangeira -> BRL -> Estrangeira
}
