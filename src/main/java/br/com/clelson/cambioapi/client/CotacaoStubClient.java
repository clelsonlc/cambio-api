package br.com.clelson.cambioapi.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class CotacaoStubClient implements CotacaoClient {
    private static final Logger log = LoggerFactory.getLogger(CotacaoStubClient.class);

    @Override
    public BigDecimal obterCotacaoEmBrl(String codigoMoeda) {
        log.debug("[STUB] Consultando cotação em BRL para a moeda: {}", codigoMoeda);

        return switch (codigoMoeda) {
            case "USD" -> new BigDecimal("5.7500");
            case "EUR" -> new BigDecimal("6.1500");
            case "GBP" -> new BigDecimal("7.3000");
            default -> throw new IllegalArgumentException("Moeda não suportada pelo serviço de cotação: " + codigoMoeda);
        };
    }
}
