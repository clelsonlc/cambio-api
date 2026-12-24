package br.com.clelson.cambioapi.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "awesomeapi.cotacao")
public record AwesomeApiProperties(
        @NotBlank(message = "A URL base da AwesomeAPI (awesomeapi.cotacao.url) é obrigatória")
        String url,

        @NotBlank(message = "A URI da AwesomeAPI (awesomeapi.cotacao.cotacao-uri) é obrigatória")
        String cotacaoUri
) {}
