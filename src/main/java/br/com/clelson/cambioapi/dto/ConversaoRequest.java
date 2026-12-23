package br.com.clelson.cambioapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record ConversaoRequest(
        @Schema(description = "Código ISO da moeda de origem", example = "USD")
        @NotBlank(message = "A moeda de origem é obrigatória")
        @Pattern(regexp = "^[A-Za-z]{3}$", message = "A moeda de origem deve seguir o padrão ISO de 3 letras (ex: USD)")
        String moedaOrigem,

        @Schema(description = "Código ISO da moeda de destino", example = "BRL")
        @NotBlank(message = "A moeda de destino é obrigatória")
        @Pattern(regexp = "^[A-Za-z]{3}$", message = "A moeda de destino deve seguir o padrão ISO de 3 letras (ex: BRL)")
        String moedaDestino,

        @Schema(description = "Valor a ser convertido", example = "1000.00")
        @NotNull(message = "O valor é obrigatório")
        @Positive(message = "O valor deve ser maior que zero")
        @Digits(integer = 12, fraction = 2, message = "O valor deve ter no máximo 12 dígitos inteiros e 2 casas decimais")
        BigDecimal valor
) {}
