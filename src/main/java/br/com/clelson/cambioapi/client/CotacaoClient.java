package br.com.clelson.cambioapi.client;

import java.math.BigDecimal;

public interface CotacaoClient {
    BigDecimal obterCotacaoEmBrl(String codigoMoeda);
}
