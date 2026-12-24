package br.com.clelson.cambioapi.client;

import br.com.clelson.cambioapi.config.AwesomeApiProperties;
import br.com.clelson.cambioapi.exception.IntegracaoCotacaoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withBadRequest;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class AwesomeApiCotacaoClientTest {
    private MockRestServiceServer mockServer;
    private AwesomeApiCotacaoClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        mockServer = MockRestServiceServer.bindTo(builder).build();

        AwesomeApiProperties properties = new AwesomeApiProperties(
                "https://awesomeapi.com.br",
                "/json/last/{moeda}-BRL"
        );
        client = new AwesomeApiCotacaoClient(builder, properties);
    }

    @Test
    @DisplayName("Deve obter cotação da AwesomeAPI mapeando bid e ask para compraME e vendaME")
    void deveObterCotacaoComSucesso() {
        String jsonResposta = """
                {
                    "USDBRL": {
                        "code": "USD",
                        "codein": "BRL",
                        "name": "Dólar Americano/Real Brasileiro",
                        "bid": "5.7012",
                        "ask": "5.7045"
                    }
                }
                """;

        mockServer.expect(requestTo("https://awesomeapi.com.br/json/last/USD-BRL"))
                .andRespond(withSuccess(jsonResposta, MediaType.APPLICATION_JSON));

        CotacaoMoeda resultado = client.obterCotacaoEmMoedaNacional("USD");

        assertEquals("USD", resultado.moeda());
        assertEquals(new BigDecimal("5.7012"), resultado.compraME());
        assertEquals(new BigDecimal("5.7045"), resultado.vendaME());
        mockServer.verify();
    }

    @Test
    @DisplayName("Deve lançar IntegracaoCotacaoException quando o JSON não contiver a chave da moeda esperada")
    void deveLancarExcecaoQuandoChaveDaMoedaEstiverAusente() {
        String jsonIncompleto = """
                {
                    "OUTRA_CHAVE": {
                        "code": "EUR",
                        "bid": "6.1000",
                        "ask": "6.2000"
                    }
                }
                """;

        mockServer.expect(requestTo("https://awesomeapi.com.br/json/last/EUR-BRL"))
                .andRespond(withSuccess(jsonIncompleto, MediaType.APPLICATION_JSON));

        IntegracaoCotacaoException excecao = assertThrows(
                IntegracaoCotacaoException.class,
                () -> client.obterCotacaoEmMoedaNacional("EUR")
        );

        assertEquals("Resposta incompleta ou moeda não encontrada na AwesomeAPI: EUR", excecao.getMessage());
        mockServer.verify();
    }

    @Test
    @DisplayName("Deve lançar IntegracaoCotacaoException quando bid ou ask vierem nulos")
    void deveLancarExcecaoQuandoBidOuAskForemNulos() {
        String jsonSemAsk = """
                {
                    "GBPBRL": {
                        "code": "GBP",
                        "bid": "7.2500"
                    }
                }
                """;

        mockServer.expect(requestTo("https://awesomeapi.com.br/json/last/GBP-BRL"))
                .andRespond(withSuccess(jsonSemAsk, MediaType.APPLICATION_JSON));

        assertThrows(IntegracaoCotacaoException.class,
                () -> client.obterCotacaoEmMoedaNacional("GBP"));
        mockServer.verify();
    }

    @Test
    @DisplayName("Deve lançar IntegracaoCotacaoException quando a AwesomeAPI retornar erro 400 ou 500")
    void deveLancarExcecaoQuandoApiRetornarErroHttp() {
        mockServer.expect(requestTo("https://awesomeapi.com.br/json/last/XYZ-BRL"))
                .andRespond(withBadRequest());

        assertThrows(IntegracaoCotacaoException.class,
                () -> client.obterCotacaoEmMoedaNacional("XYZ"));
        mockServer.verify();

        mockServer.reset();

        mockServer.expect(requestTo("https://awesomeapi.com.br/json/last/USD-BRL"))
                .andRespond(withServerError());

        assertThrows(IntegracaoCotacaoException.class,
                () -> client.obterCotacaoEmMoedaNacional("USD"));
        mockServer.verify();
    }
}