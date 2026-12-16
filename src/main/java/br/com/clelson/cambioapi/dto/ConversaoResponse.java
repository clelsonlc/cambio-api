package br.com.clelson.cambioapi.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ConversaoResponse(
        String moedaOrigem,
        String moedaDestino,
        BigDecimal valorOriginal,
        BigDecimal taxaAplicada,
        BigDecimal iofCalculado,
        BigDecimal valorFinal,
        LocalDateTime dataHoraOperacao
) {}
