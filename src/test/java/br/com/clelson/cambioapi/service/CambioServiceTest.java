package br.com.clelson.cambioapi.service;

import br.com.clelson.cambioapi.client.CotacaoClient;
import br.com.clelson.cambioapi.client.CotacaoMoeda;
import br.com.clelson.cambioapi.dto.ConversaoRequest;
import br.com.clelson.cambioapi.dto.ConversaoResponse;
import br.com.clelson.cambioapi.model.OperacaoCambio;
import br.com.clelson.cambioapi.model.TipoOperacao;
import br.com.clelson.cambioapi.repository.OperacaoCambioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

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

    @Mock
    private OperacaoCambioRepository repository;

    @Mock
    private CotacaoClient cotacaoClient;

    @InjectMocks
    private CambioService cambioService;

    @Test
    @DisplayName("Deve realizar VENDA (USD -> BRL) usando compraBrl da instituição")
    void deveRealizarVendaUsdParaBrlComSpread() {
        // Arrange: compraBrl = 5.7000 | 1000.00 * 5.7000 = 5700.00 | IOF (1.1%) = 62.70 | Líquido = 5637.30
        ConversaoRequest request = new ConversaoRequest("USD", "BRL", new BigDecimal("1000.00"));
        when(cotacaoClient.obterCotacaoEmBrl("USD"))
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
        assertEquals(new BigDecimal("62.70"), response.iofCalculado());
        assertEquals(new BigDecimal("5637.30"), response.valorFinal());
        assertNotNull(response.dataHoraOperacao());

        verify(cotacaoClient, times(1)).obterCotacaoEmBrl("USD");
        verify(repository, times(1)).save(any(OperacaoCambio.class));
    }

    @Test
    @DisplayName("Deve realizar COMPRA (BRL -> USD) usando vendaBrl da instituição")
    void deveRealizarCompraBrlParaUsdComSpread() {
        // Arrange: vendaBrl = 5.8000 | 5800.00 / 5.8000 = 1000.000000 | IOF (1.1%) = 11.00 | Líquido = 989.00
        ConversaoRequest request = new ConversaoRequest("BRL", "USD", new BigDecimal("5800.00"));
        when(cotacaoClient.obterCotacaoEmBrl("USD"))
                .thenReturn(new CotacaoMoeda("USD", new BigDecimal("5.7000"), new BigDecimal("5.8000")));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // Act
        ConversaoResponse response = cambioService.calcularConversao(request);

        // Assert
        assertEquals("BRL", response.moedaOrigem());
        assertEquals("USD", response.moedaDestino());
        assertEquals(TipoOperacao.COMPRA, response.tipoOperacao());
        assertEquals(new BigDecimal("0.172414"), response.taxaAplicada());
        assertEquals(new BigDecimal("11.00"), response.iofCalculado());
        assertEquals(new BigDecimal("989.00"), response.valorFinal());

        verify(cotacaoClient, times(1)).obterCotacaoEmBrl("USD");
        verify(repository, times(1)).save(any(OperacaoCambio.class));
    }

    @Test
    @DisplayName("Deve realizar ARBITRAGEM (USD -> EUR) usando compraBrl na origem e vendaBrl no destino")
    void deveRealizarArbitragemUsdParaEurComSpread() {
        // Arrange:
        // Perna 1 (USD -> BRL): 1000.00 * 5.7000 (compraBrl) = 5700.00 BRL
        // Perna 2 (BRL -> EUR): 5700.00 / 6.2000 (vendaBrl) = 919.354839 EUR bruto
        // IOF (1.1%): 10.112903 -> 10.11 | Líquido: 909.24
        ConversaoRequest request = new ConversaoRequest("USD", "EUR", new BigDecimal("1000.00"));
        when(cotacaoClient.obterCotacaoEmBrl("USD"))
                .thenReturn(new CotacaoMoeda("USD", new BigDecimal("5.7000"), new BigDecimal("5.8000")));
        when(cotacaoClient.obterCotacaoEmBrl("EUR"))
                .thenReturn(new CotacaoMoeda("EUR", new BigDecimal("6.1000"), new BigDecimal("6.2000")));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // Act
        ConversaoResponse response = cambioService.calcularConversao(request);

        // Assert
        assertEquals("USD", response.moedaOrigem());
        assertEquals("EUR", response.moedaDestino());
        assertEquals(TipoOperacao.ARBITRAGEM, response.tipoOperacao());
        assertEquals(new BigDecimal("0.919355"), response.taxaAplicada());
        assertEquals(new BigDecimal("10.11"), response.iofCalculado());
        assertEquals(new BigDecimal("909.24"), response.valorFinal());

        verify(cotacaoClient, times(1)).obterCotacaoEmBrl("USD");
        verify(cotacaoClient, times(1)).obterCotacaoEmBrl("EUR");
        verify(repository, times(1)).save(any(OperacaoCambio.class));
    }

    @Test
    @DisplayName("Deve validar arredondamento bancário HALF_EVEN e moedas em minúsculo")
    void deveConverterMoedasEmMinusculoComHalfEven() {
        // Arrange: compraBrl = 6.1500 | 100.00 * 6.1500 = 615.00 | IOF = 6.765 -> HALF_EVEN = 6.76 | Líquido = 608.24
        ConversaoRequest request = new ConversaoRequest("eur", "brl", new BigDecimal("100.00"));
        when(cotacaoClient.obterCotacaoEmBrl("EUR"))
                .thenReturn(new CotacaoMoeda("EUR", new BigDecimal("6.1500"), new BigDecimal("6.2500")));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // Act
        ConversaoResponse response = cambioService.calcularConversao(request);

        // Assert
        assertEquals("EUR", response.moedaOrigem());
        assertEquals("BRL", response.moedaDestino());
        assertEquals(TipoOperacao.VENDA, response.tipoOperacao());
        assertEquals(new BigDecimal("6.76"), response.iofCalculado());
        assertEquals(new BigDecimal("608.24"), response.valorFinal());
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
        when(cotacaoClient.obterCotacaoEmBrl("JPY"))
                .thenThrow(new IllegalArgumentException("Moeda não suportada pelo serviço de cotação: JPY"));

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> cambioService.calcularConversao(request)
        );

        assertEquals("Moeda não suportada pelo serviço de cotação: JPY", excecao.getMessage());
        verifyNoInteractions(repository);
    }
}
