package br.com.clelson.cambioapi.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@Profile("!integracao & !awesomeapi")
public class CotacaoStubClient implements CotacaoClient {
    private static final Logger log = LoggerFactory.getLogger(CotacaoStubClient.class);

    @Override
    public CotacaoMoeda obterCotacaoEmMoedaNacional(String codigoMoeda) {
        log.debug("[STUB] Consultando cotações (compra/venda) em BRL para: {}", codigoMoeda);

        return switch (codigoMoeda) {
            case "USD" -> new CotacaoMoeda("USD", new BigDecimal("5.7000"), new BigDecimal("5.8000"));
            case "EUR" -> new CotacaoMoeda("EUR", new BigDecimal("6.1000"), new BigDecimal("6.2000"));
            case "GBP" -> new CotacaoMoeda("GBP", new BigDecimal("7.2500"), new BigDecimal("7.3500"));
            default -> throw new IllegalArgumentException("Moeda não suportada pelo serviço de cotação: " + codigoMoeda);
        };
    }
}
