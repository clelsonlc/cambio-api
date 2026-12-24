package br.com.clelson.cambioapi.client;

import br.com.clelson.cambioapi.config.AwesomeApiProperties;
import br.com.clelson.cambioapi.exception.IntegracaoCotacaoException;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.util.Map;

@Component
@Profile("awesomeapi")
public class AwesomeApiCotacaoClient implements CotacaoClient {
    private static final Logger log = LoggerFactory.getLogger(AwesomeApiCotacaoClient.class);
    private final RestClient restClient;
    private final String cotacaoUri;

    private record AwesomeApiItem(String code, BigDecimal bid, BigDecimal ask) {}

    public AwesomeApiCotacaoClient(RestClient.Builder builder, AwesomeApiProperties properties) {
        this.restClient = builder.baseUrl(properties.url()).build();
        this.cotacaoUri = properties.cotacaoUri();
    }

    @Override
    public CotacaoMoeda obterCotacaoEmMoedaNacional(String codigoMoeda) {
        log.info("[HTTP - AwesomeAPI] Consultando cotação para a moeda: {}", codigoMoeda);
        try {
            return getCotacaoMoeda(codigoMoeda);
        } catch (RestClientException ex) {
            throw new IntegracaoCotacaoException("Erro ao comunicar com a AwesomeAPI para a moeda: " + codigoMoeda, ex);
        }
    }

    private @NonNull CotacaoMoeda getCotacaoMoeda(String codigoMoeda) {
        Map<String, AwesomeApiItem> resposta = restClient.get()
                .uri(cotacaoUri, codigoMoeda)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        String chavePar = codigoMoeda + "BRL";
        AwesomeApiItem item = (resposta != null) ? resposta.get(chavePar) : null;

        if (item == null || item.bid() == null || item.ask() == null) {
            throw new IntegracaoCotacaoException("Resposta incompleta ou moeda não encontrada na AwesomeAPI: " + codigoMoeda, null);
        }

        return new CotacaoMoeda(codigoMoeda, item.bid(), item.ask());
    }
}