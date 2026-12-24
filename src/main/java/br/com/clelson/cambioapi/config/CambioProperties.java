package br.com.clelson.cambioapi.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;

@Validated
@ConfigurationProperties(prefix = "app.cambio")
public record CambioProperties(
        @NotNull(message = "As configurações de IOF (app.cambio.iof) são obrigatórias")
        @Valid
        Iof iof
) {

    public record Iof(
            @NotNull(message = "A alíquota de IOF para compra de ME (app.cambio.iof.compra-me) é obrigatória")
            @DecimalMin(value = "0.0", inclusive = true, message = "A alíquota de compra de ME não pode ser negativa")
            @DecimalMax(value = "1.0", inclusive = true, message = "A alíquota de compra de ME deve ser expressa em decimal (ex: 0.0038)")
            BigDecimal compraMe,

            @NotNull(message = "A alíquota de IOF para venda de ME (app.cambio.iof.venda-me) é obrigatória")
            @DecimalMin(value = "0.0", inclusive = true, message = "A alíquota de venda de ME não pode ser negativa")
            @DecimalMax(value = "1.0", inclusive = true, message = "A alíquota de venda de ME deve ser expressa em decimal (ex: 0.0110)")
            BigDecimal vendaMe
    ) {}
}
