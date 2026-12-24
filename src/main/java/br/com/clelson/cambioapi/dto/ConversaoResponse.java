package br.com.clelson.cambioapi.dto;

import br.com.clelson.cambioapi.model.OperacaoCambio;
import br.com.clelson.cambioapi.model.TipoOperacao;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ConversaoResponse(
        @Schema(example = "USD")
        String moedaOrigem,

        @Schema(example = "BRL")
        String moedaDestino,

        @Schema(example = "VENDA")
        TipoOperacao tipoOperacao,

        @Schema(example = "1000.00")
        BigDecimal valorOriginal,

        @Schema(example = "5.750000")
        BigDecimal taxaAplicada,

        @Schema(example = "63.25")
        BigDecimal iofCalculado,

        @Schema(example = "5686.75")
        BigDecimal valorFinal,

        @Schema(example = "2026-12-23T13:44:00")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime dataHoraOperacao
) {
    public static ConversaoResponse fromEntity(OperacaoCambio operacaoCambio) {
        return new ConversaoResponse(
                operacaoCambio.getMoedaOrigem(),
                operacaoCambio.getMoedaDestino(),
                operacaoCambio.getTipoOperacao(),
                operacaoCambio.getValorOriginal(),
                operacaoCambio.getTaxaAplicada(),
                operacaoCambio.getIofCalculado(),
                operacaoCambio.getValorFinal(),
                operacaoCambio.getDataHoraOperacao()
        );
    }
}
