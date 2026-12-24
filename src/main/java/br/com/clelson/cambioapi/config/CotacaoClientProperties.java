package br.com.clelson.cambioapi.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "cotacao.service")
public record CotacaoClientProperties(
        @NotBlank(message = "A URL base do serviço de cotações (cotacao.service.url) é obrigatória")
        String url,

        @NotBlank(message = "O path do endpoint de cotações (cotacao.service.cotacao-uri) é obrigatório")
        String cotacaoUri
) {}
