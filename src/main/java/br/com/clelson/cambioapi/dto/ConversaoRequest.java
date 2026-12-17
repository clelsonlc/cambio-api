package br.com.clelson.cambioapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record ConversaoRequest(
        @NotBlank(message = "A moeda de origem é obrigatória")
        String moedaOrigem,

        @NotBlank(message = "A moeda de destino é obrigatória")
        String moedaDestino,

        @NotNull(message = "O valor é obrigatório")
        @Positive(message = "O valor deve ser maior que zero")
        BigDecimal valor
) {}
