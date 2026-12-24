package br.com.clelson.cambioapi.service;

import br.com.clelson.cambioapi.client.CotacaoClient;
import br.com.clelson.cambioapi.client.CotacaoMoeda;
import br.com.clelson.cambioapi.config.CambioProperties;
import br.com.clelson.cambioapi.dto.ConversaoRequest;
import br.com.clelson.cambioapi.dto.ConversaoResponse;
import br.com.clelson.cambioapi.model.OperacaoCambio;
import br.com.clelson.cambioapi.model.TipoOperacao;
import br.com.clelson.cambioapi.repository.OperacaoCambioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CambioServiceTest {

    private static final Instant INSTANTE_FIXO = Instant.parse("2026-12-24T12:00:00Z");

    @Mock
    private OperacaoCambioRepository repository;

    @Mock
    private CotacaoClient cotacaoClient;

    private CambioService cambioService;

    @BeforeEach
    void setUp() {
        Clock clockFixo = Clock.fixed(INSTANTE_FIXO, ZoneOffset.UTC);
        CambioProperties properties = new CambioProperties(
                // aliquotas conhecidas para que os resultados sejam conhecidos
                new CambioProperties.Iof(
                        new BigDecimal("0.0038"),
                        new BigDecimal("0.0110")
                )
        );
        cambioService = new CambioService(clockFixo, properties, repository, cotacaoClient);
    }

    @Test
    @DisplayName("Deve realizar VENDA (USD -> BRL) usando compraME e alíquota de 0,38% sobre BRL")
    void deveRealizarVendaUsdParaBrlComSpread() {
        // Arrange:
        // compraME = 5.7000 | Bruto BRL: 1000.00 * 5.7000 = 5700.00
        // IOF (0.38% sobre 5700.00): 21.66 | Líquido BRL: 5700.00 - 21.66 = 5678.34
        ConversaoRequest request = new ConversaoRequest("USD", "BRL", new BigDecimal("1000.00"));
        when(cotacaoClient.obterCotacaoEmMoedaNacional("USD"))
                .thenReturn(new CotacaoMoeda("USD", new BigDecimal("5.7000"), new BigDecimal("5.8000")));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // Act
        ConversaoResponse response = cambioService.calcularConversao(request);

        // Assert
        assertNotNull(response);
        assertEquals("USD", response.moedaOrigem());
        assertEquals("BRL", response.moedaDestino());
        assertEquals(TipoOperacao.VENDA, response.tipoOperacao());
        assertEquals(new BigDecimal("5.7000"), response.taxaAplicada());
        assertEquals(new BigDecimal("21.66"), response.iofCalculado());
        assertEquals(new BigDecimal("5678.34"), response.valorFinal());
        assertEquals(LocalDateTime.ofInstant(INSTANTE_FIXO, ZoneOffset.UTC), response.dataHoraOperacao());

        verify(cotacaoClient, times(1)).obterCotacaoEmMoedaNacional("USD");
        verify(repository, times(1)).save(any(OperacaoCambio.class));
    }

    @Test
    @DisplayName("Deve realizar COMPRA (BRL -> USD) usando vendaME e alíquota de 1,10% sobre BRL")
    void deveRealizarCompraBrlParaUsdComSpread() {
        // Arrange:
        // vendaME = 5.8000 | Taxa: 1 / 5.8000 = 0.17241379
        // IOF (1.10% sobre 5800.00): 63.80 | Líquido BRL: 5800.00 - 63.80 = 5736.20
        // Líquido USD: 5736.20 / 5.8000 = 989.00
        ConversaoRequest request = new ConversaoRequest("BRL", "USD", new BigDecimal("5800.00"));
        when(cotacaoClient.obterCotacaoEmMoedaNacional("USD"))
                .thenReturn(new CotacaoMoeda("USD", new BigDecimal("5.7000"), new BigDecimal("5.8000")));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // Act
        ConversaoResponse response = cambioService.calcularConversao(request);

        // Assert
        assertEquals("BRL", response.moedaOrigem());
        assertEquals("USD", response.moedaDestino());
        assertEquals(TipoOperacao.COMPRA, response.tipoOperacao());
        assertEquals(new BigDecimal("0.17241379"), response.taxaAplicada());
        assertEquals(new BigDecimal("63.80"), response.iofCalculado());
        assertEquals(new BigDecimal("989.00"), response.valorFinal());

        verify(cotacaoClient, times(1)).obterCotacaoEmMoedaNacional("USD");
        verify(repository, times(1)).save(any(OperacaoCambio.class));
    }

    @Test
    @DisplayName("Deve realizar ARBITRAGEM (USD -> EUR) cobrando 2 IOFs em moeda nacional")
    void deveRealizarArbitragemUsdParaEurComSpread() {
        // Arrange:
        // Perna 1 (USD -> BRL): 1000.00 * 5.7000 = 5700.00 BRL | IOF1 (0.38%) = 21.66 | Líquido1 = 5678.34 BRL
        // Perna 2 (BRL -> EUR): Base = 5678.34 BRL | IOF2 (1.10%) = 62.46174 -> 62.46 | Líquido2 = 5615.88 BRL
        // Conversão EUR: 5615.88 / 6.2000 = 905.787096 -> 905.79 EUR
        // IOF Total MN: 21.66 + 62.46 = 84.12 BRL
        // Taxa efetiva: 5.7000 * (1 / 6.2000 = 0.16129032) = 0.919354824 -> 0.919355
        ConversaoRequest request = new ConversaoRequest("USD", "EUR", new BigDecimal("1000.00"));
        when(cotacaoClient.obterCotacaoEmMoedaNacional("USD"))
                .thenReturn(new CotacaoMoeda("USD", new BigDecimal("5.7000"), new BigDecimal("5.8000")));
        when(cotacaoClient.obterCotacaoEmMoedaNacional("EUR"))
                .thenReturn(new CotacaoMoeda("EUR", new BigDecimal("6.1000"), new BigDecimal("6.2000")));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // Act
        ConversaoResponse response = cambioService.calcularConversao(request);

        // Assert
        assertEquals("USD", response.moedaOrigem());
        assertEquals("EUR", response.moedaDestino());
        assertEquals(TipoOperacao.ARBITRAGEM, response.tipoOperacao());
        assertEquals(new BigDecimal("0.919355"), response.taxaAplicada());
        assertEquals(new BigDecimal("84.12"), response.iofCalculado());
        assertEquals(new BigDecimal("905.79"), response.valorFinal());

        verify(cotacaoClient, times(1)).obterCotacaoEmMoedaNacional("USD");
        verify(cotacaoClient, times(1)).obterCotacaoEmMoedaNacional("EUR");
        verify(repository, times(1)).save(any(OperacaoCambio.class));
    }

    @Test
    @DisplayName("Deve validar arredondamento bancário HALF_EVEN e moedas em minúsculo")
    void deveConverterMoedasEmMinusculoComHalfEven() {
        // Arrange:
        // compraME = 6.2500 | 100.00 * 6.2500 = 625.00 BRL
        // IOF (0.38% sobre 625.00): 2.375 -> HALF_EVEN = 2.38 | Líquido = 622.62 BRL
        ConversaoRequest request = new ConversaoRequest("eur", "brl", new BigDecimal("100.00"));
        when(cotacaoClient.obterCotacaoEmMoedaNacional("EUR"))
                .thenReturn(new CotacaoMoeda("EUR", new BigDecimal("6.2500"), new BigDecimal("6.3500")));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // Act
        ConversaoResponse response = cambioService.calcularConversao(request);

        // Assert
        assertEquals("EUR", response.moedaOrigem());
        assertEquals("BRL", response.moedaDestino());
        assertEquals(TipoOperacao.VENDA, response.tipoOperacao());
        assertEquals(new BigDecimal("2.38"), response.iofCalculado());
        assertEquals(new BigDecimal("622.62"), response.valorFinal());
        verify(repository, times(1)).save(any(OperacaoCambio.class));
    }

    @Test
    @DisplayName("Deve rejeitar operação BRL -> BRL sem acionar cotacaoClient nem repository")
    void deveRejeitarOrigemEDestinoBrl() {
        ConversaoRequest request = new ConversaoRequest("BRL", "BRL", new BigDecimal("500.00"));

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> cambioService.calcularConversao(request)
        );

        assertEquals("Operação inválida: origem e destino não podem ser ambos moeda nacional (BRL).", excecao.getMessage());
        verifyNoInteractions(cotacaoClient);
        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("Deve repassar exceção quando o cliente de cotação não suportar a moeda")
    void deveLancarExcecaoParaMoedaNaoSuportada() {
        ConversaoRequest request = new ConversaoRequest("JPY", "BRL", new BigDecimal("500.00"));
        when(cotacaoClient.obterCotacaoEmMoedaNacional("JPY"))
                .thenThrow(new IllegalArgumentException("Moeda não suportada pelo serviço de cotação: JPY"));

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> cambioService.calcularConversao(request)
        );

        assertEquals("Moeda não suportada pelo serviço de cotação: JPY", excecao.getMessage());
        verifyNoInteractions(repository);
    }
}
