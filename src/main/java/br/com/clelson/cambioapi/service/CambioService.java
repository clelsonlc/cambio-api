package br.com.clelson.cambioapi.service;

import br.com.clelson.cambioapi.dto.ConversaoRequest;
import br.com.clelson.cambioapi.dto.ConversaoResponse;
import br.com.clelson.cambioapi.model.OperacaoCambio;
import br.com.clelson.cambioapi.repository.OperacaoCambioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CambioService {

    private static final BigDecimal ALIQUOTA_IOF = new BigDecimal("0.011");
    private final OperacaoCambioRepository repository;

    public CambioService(OperacaoCambioRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ConversaoResponse calcularConversao(ConversaoRequest request) {
        String origem = request.moedaOrigem().toUpperCase();
        String destino = request.moedaDestino().toUpperCase();
        String par = origem + "_" + destino;

        BigDecimal taxa = switch (par) {
            case "USD_BRL" -> new BigDecimal("5.7500");
            case "EUR_BRL" -> new BigDecimal("6.1500");
            case "BRL_USD" -> new BigDecimal("0.1739");
            case "BRL_EUR" -> new BigDecimal("0.1626");
            default -> throw new IllegalArgumentException("Par de moedas não suportado: " + par);
        };

        BigDecimal valorBruto = request.valor().multiply(taxa);
        BigDecimal iof = valorBruto.multiply(ALIQUOTA_IOF).setScale(2, RoundingMode.HALF_EVEN);
        BigDecimal valorLiquido = valorBruto.subtract(iof).setScale(2, RoundingMode.HALF_EVEN);
        LocalDateTime agora = LocalDateTime.now();

        // Persiste no MySQL
        OperacaoCambio operacao = new OperacaoCambio(
                origem, destino, request.valor(), taxa, iof, valorLiquido, agora
        );
        repository.save(operacao);

        return new ConversaoResponse(origem, destino, request.valor(), taxa, iof, valorLiquido, agora);
    }

    public List<OperacaoCambio> listarHistorico() {
        return repository.findAll();
    }
}
