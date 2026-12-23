package br.com.clelson.cambioapi.service;

import br.com.clelson.cambioapi.client.CotacaoClient;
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
    @DisplayName("Deve realizar VENDA (USD -> BRL) com IOF e salvar no repositório")
    void deveRealizarVendaUsdParaBrlComSucesso() {
        // Arrange: 1000.00 * 5.7500 = 5750.00 bruto | IOF (1.1%) = 63.25 | Líquido = 5686.75
        ConversaoRequest request = new ConversaoRequest("USD", "BRL", new BigDecimal("1000.00"));
        when(cotacaoClient.obterCotacaoEmBrl("USD")).thenReturn(new BigDecimal("5.7500"));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // Act
        ConversaoResponse response = cambioService.calcularConversao(request);

        // Assert
        assertNotNull(response);
        assertEquals("USD", response.moedaOrigem());
        assertEquals("BRL", response.moedaDestino());
        assertEquals(TipoOperacao.VENDA, response.tipoOperacao());
        assertEquals(new BigDecimal("5.7500"), response.taxaAplicada());
        assertEquals(new BigDecimal("63.25"), response.iofCalculado());
        assertEquals(new BigDecimal("5686.75"), response.valorFinal());
        assertNotNull(response.dataHoraOperacao());

        verify(cotacaoClient, times(1)).obterCotacaoEmBrl("USD");
        verify(repository, times(1)).save(any(OperacaoCambio.class));
    }

    @Test
    @DisplayName("Deve realizar COMPRA (BRL -> USD) dividindo pela cotação em BRL")
    void deveRealizarCompraBrlParaUsdComSucesso() {
        // Arrange: 5750.00 / 5.7500 = 1000.000000 bruto | IOF (1.1%) = 11.00 | Líquido = 989.00
        ConversaoRequest request = new ConversaoRequest("BRL", "USD", new BigDecimal("5750.00"));
        when(cotacaoClient.obterCotacaoEmBrl("USD")).thenReturn(new BigDecimal("5.7500"));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // Act
        ConversaoResponse response = cambioService.calcularConversao(request);

        // Assert
        assertEquals("BRL", response.moedaOrigem());
        assertEquals("USD", response.moedaDestino());
        assertEquals(TipoOperacao.COMPRA, response.tipoOperacao());
        assertEquals(new BigDecimal("0.173913"), response.taxaAplicada());
        assertEquals(new BigDecimal("11.00"), response.iofCalculado());
        assertEquals(new BigDecimal("989.00"), response.valorFinal());

        verify(cotacaoClient, times(1)).obterCotacaoEmBrl("USD");
        verify(repository, times(1)).save(any(OperacaoCambio.class));
    }

    @Test
    @DisplayName("Deve realizar ARBITRAGEM (USD -> EUR) passando pelo BRL")
    void deveRealizarArbitragemUsdParaEurComSucesso() {
        // Arrange:
        // Perna 1 (USD -> BRL): 1000.00 * 5.7500 = 5750.00 BRL
        // Perna 2 (BRL -> EUR): 5750.00 / 6.1500 = 934.959350 EUR bruto
        // IOF (1.1%): 10.28455285 -> 10.28 | Líquido: 924.68
        ConversaoRequest request = new ConversaoRequest("USD", "EUR", new BigDecimal("1000.00"));
        when(cotacaoClient.obterCotacaoEmBrl("USD")).thenReturn(new BigDecimal("5.7500"));
        when(cotacaoClient.obterCotacaoEmBrl("EUR")).thenReturn(new BigDecimal("6.1500"));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // Act
        ConversaoResponse response = cambioService.calcularConversao(request);

        // Assert
        assertEquals("USD", response.moedaOrigem());
        assertEquals("EUR", response.moedaDestino());
        assertEquals(TipoOperacao.ARBITRAGEM, response.tipoOperacao());
        assertEquals(new BigDecimal("0.934959"), response.taxaAplicada());
        assertEquals(new BigDecimal("10.28"), response.iofCalculado());
        assertEquals(new BigDecimal("924.68"), response.valorFinal());

        verify(cotacaoClient, times(1)).obterCotacaoEmBrl("USD");
        verify(cotacaoClient, times(1)).obterCotacaoEmBrl("EUR");
        verify(repository, times(1)).save(any(OperacaoCambio.class));
    }

    @Test
    @DisplayName("Deve converter moedas informadas em letras minúsculas e validar arredondamento HALF_EVEN")
    void deveConverterMoedasEmMinusculoComHalfEven() {
        // Arrange: 100.00 * 6.1500 = 615.00 | IOF (1.1%) = 6.765 -> HALF_EVEN = 6.76 | Líquido = 608.24
        ConversaoRequest request = new ConversaoRequest("eur", "brl", new BigDecimal("100.00"));
        when(cotacaoClient.obterCotacaoEmBrl("EUR")).thenReturn(new BigDecimal("6.1500"));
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
    @DisplayName("Deve rejeitar operação quando origem e destino forem moeda nacional (BRL -> BRL)")
    void deveRejeitarOrigemEDestinoBrl() {
        // Arrange
        ConversaoRequest request = new ConversaoRequest("BRL", "BRL", new BigDecimal("500.00"));

        // Act & Assert
        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> cambioService.calcularConversao(request)
        );

        assertEquals("Operação inválida: origem e destino não podem ser ambos moeda nacional (BRL).", excecao.getMessage());
        verifyNoInteractions(cotacaoClient);
        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("Deve rejeitar operação quando origem e destino forem a mesma moeda estrangeira")
    void deveRejeitarMoedasEstrangeirasIguais() {
        // Arrange
        ConversaoRequest request = new ConversaoRequest("USD", "USD", new BigDecimal("500.00"));

        // Act & Assert
        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> cambioService.calcularConversao(request)
        );

        assertEquals("A moeda de origem e destino não podem ser iguais: USD", excecao.getMessage());
        verifyNoInteractions(cotacaoClient);
        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("Deve repassar exceção quando o cliente de cotação não suportar a moeda")
    void deveLancarExcecaoParaMoedaNaoSuportada() {
        // Arrange
        ConversaoRequest request = new ConversaoRequest("JPY", "BRL", new BigDecimal("500.00"));
        when(cotacaoClient.obterCotacaoEmBrl("JPY"))
                .thenThrow(new IllegalArgumentException("Moeda não suportada pelo serviço de cotação: JPY"));

        // Act & Assert
        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> cambioService.calcularConversao(request)
        );

        assertEquals("Moeda não suportada pelo serviço de cotação: JPY", excecao.getMessage());
        verifyNoInteractions(repository);
    }
}
