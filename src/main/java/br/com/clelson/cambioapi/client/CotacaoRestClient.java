package br.com.clelson.cambioapi.client;

import br.com.clelson.cambioapi.exception.IntegracaoCotacaoException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;

@Component
@Profile("integracao")
public class CotacaoRestClient implements CotacaoClient {
    private static final Logger log = LoggerFactory.getLogger(CotacaoRestClient.class);
    private final RestClient restClient;

    public CotacaoRestClient(
            RestClient.Builder builder,
            @Value("${cotacao.service.url:http://localhost:8081}") String baseUrl
    ) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    @Override
    public CotacaoMoeda obterCotacaoEmBrl(String codigoMoeda) {
        log.info("[HTTP] Consultando microsserviço de cotações para a moeda: {}", codigoMoeda);

        try {
            CotacaoMoeda cotacao = restClient.get()
                    .uri("/api/v1/cotacoes/{moeda}/brl", codigoMoeda)
                    .retrieve()
                    .body(CotacaoMoeda.class);

            if (cotacao == null || cotacao.compraBrl() == null || cotacao.vendaBrl() == null)
                throw new IntegracaoCotacaoException("Resposta incompleta do microsserviço de cotações para: " + codigoMoeda, null);

            return cotacao;
        } catch (RestClientException ex) {
            throw new IntegracaoCotacaoException("Erro ao comunicar com o microsserviço de cotações", ex);
        }
    }
}
