package br.com.clelson.cambioapi.service;

import br.com.clelson.cambioapi.dto.ConversaoRequest;
import br.com.clelson.cambioapi.dto.ConversaoResponse;
import br.com.clelson.cambioapi.model.OperacaoCambio;
import br.com.clelson.cambioapi.repository.OperacaoCambioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) // Habilita o Mockito sem subir o servidor Spring
class CambioServiceTest {

    @Mock // Cria um repositório falso (simulado)
    private OperacaoCambioRepository repository;

    @InjectMocks // Cria a instância real do CambioService e injeta o repository falso nele
    private CambioService cambioService;

    @Test
    @DisplayName("Deve calcular conversão de USD para BRL com IOF e salvar no repositório")
    void deveCalcularConversaoUsdParaBrlComSucesso() {
        // 1. Arrange (Preparação)
        // 1000.00 * 5.7500 = 5750.00 bruto | IOF (1.1%) = 63.25 | Líquido = 5686.75
        ConversaoRequest request = new ConversaoRequest("USD", "BRL", new BigDecimal("1000.00"));
        // Configura o mock para retornar a própria entidade salva (evitando retorno null no log)
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // 2. Act (Execução)
        ConversaoResponse response = cambioService.calcularConversao(request);

        // 3. Assert (Verificações)
        assertNotNull(response);
        assertEquals("USD", response.moedaOrigem());
        assertEquals("BRL", response.moedaDestino());
        assertEquals(new BigDecimal("5.7500"), response.taxaAplicada());
        assertEquals(new BigDecimal("63.25"), response.iofCalculado());
        assertEquals(new BigDecimal("5686.75"), response.valorFinal());
        assertNotNull(response.dataHoraOperacao());

        // Garante que o service chamou o save() do banco exatamente 1 vez
        verify(repository, times(1)).save(any(OperacaoCambio.class));
    }

    @Test
    @DisplayName("Deve converter moedas informadas em letras minúsculas (eur para brl)")
    void deveConverterMoedasEmMinusculo() {
        // Arrange
        // 100.00 * 6.1500 = 615.00 bruto | IOF (1.1%) = 6.765 -> arredonda HALF_EVEN para 6.76 | Líquido = 608.24
        ConversaoRequest request = new ConversaoRequest("eur", "brl", new BigDecimal("100.00"));
        // Configura o mock para retornar a própria entidade salva (evitando retorno null no log)
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // Act
        ConversaoResponse response = cambioService.calcularConversao(request);

        // Assert
        assertEquals("EUR", response.moedaOrigem());
        assertEquals("BRL", response.moedaDestino());
        assertEquals(new BigDecimal("6.76"), response.iofCalculado());
        assertEquals(new BigDecimal("608.24"), response.valorFinal());
        verify(repository, times(1)).save(any(OperacaoCambio.class));
    }

    @Test
    @DisplayName("Deve lançar IllegalArgumentException quando o par de moedas não for suportado")
    void deveLancarExcecaoParaParDeMoedasInvalido() {
        // Arrange
        ConversaoRequest request = new ConversaoRequest("JPY", "BRL", new BigDecimal("500.00"));

        // Act & Assert
        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> cambioService.calcularConversao(request)
        );

        assertEquals("Par de moedas não suportado: JPY_BRL", excecao.getMessage());

        // Garante que, em caso de erro, NADA foi enviado para o banco de dados
        verifyNoInteractions(repository);
    }
}
