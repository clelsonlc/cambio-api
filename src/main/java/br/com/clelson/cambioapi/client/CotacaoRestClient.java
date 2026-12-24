package br.com.clelson.cambioapi.client;

import br.com.clelson.cambioapi.config.CotacaoClientProperties;
import br.com.clelson.cambioapi.exception.IntegracaoCotacaoException;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
@Profile("integracao")
public class CotacaoRestClient implements CotacaoClient {
    private static final Logger log = LoggerFactory.getLogger(CotacaoRestClient.class);
    private final RestClient restClient;
    private final String cotacaoUri;

    public CotacaoRestClient(RestClient.Builder builder, CotacaoClientProperties properties) {
        this.restClient = builder.baseUrl(properties.url()).build();
        this.cotacaoUri = properties.cotacaoUri();
    }

    @Override
    public CotacaoMoeda obterCotacaoEmMoedaNacional(String codigoMoeda) {
        log.info("[HTTP] Consultando microsserviço de cotações para a moeda: {}", codigoMoeda);
        try {
            return getCotacaoMoeda(codigoMoeda);
        } catch (RestClientException ex) {
            throw new IntegracaoCotacaoException("Erro ao comunicar com o microsserviço de cotações", ex);
        }
    }

    private @NonNull CotacaoMoeda getCotacaoMoeda(String codigoMoeda) {
        CotacaoMoeda cotacao = restClient.get()
                .uri(cotacaoUri, codigoMoeda)
                .retrieve()
                .body(CotacaoMoeda.class);
        if (cotacao == null || cotacao.compraME() == null || cotacao.vendaME() == null)
            throw new IntegracaoCotacaoException("Resposta incompleta do microsserviço de cotações para: " + codigoMoeda, null);
        return cotacao;
    }
}
