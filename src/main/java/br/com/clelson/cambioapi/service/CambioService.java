package br.com.clelson.cambioapi.service;

import br.com.clelson.cambioapi.client.CotacaoClient;
import br.com.clelson.cambioapi.client.CotacaoMoeda;
import br.com.clelson.cambioapi.dto.ConversaoRequest;
import br.com.clelson.cambioapi.dto.ConversaoResponse;
import br.com.clelson.cambioapi.model.OperacaoCambio;
import br.com.clelson.cambioapi.model.TipoOperacao;
import br.com.clelson.cambioapi.repository.OperacaoCambioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class CambioService {
    private static final Logger log = LoggerFactory.getLogger(CambioService.class);
    private static final String MOEDA_NACIONAL = "BRL";
    private static final BigDecimal ALIQUOTA_IOF = new BigDecimal("0.011");

    private final OperacaoCambioRepository repository;
    private final CotacaoClient cotacaoClient;

    public CambioService(OperacaoCambioRepository repository, CotacaoClient cotacaoClient) {
        this.repository = repository;
        this.cotacaoClient = cotacaoClient;
    }

    @Transactional
    public ConversaoResponse calcularConversao(ConversaoRequest request) {
        String origem = request.moedaOrigem().trim().toUpperCase(Locale.ROOT);
        String destino = request.moedaDestino().trim().toUpperCase(Locale.ROOT);

        TipoOperacao tipoOperacao = TipoOperacao.identificar(origem, destino);
        log.info("Iniciando conversão: tipo={}, origem={}, destino={}, valorOriginal={}",
                tipoOperacao, origem, destino, request.valor());

        BigDecimal valorBrutoDestino;
        BigDecimal taxaEfetiva;

        switch (tipoOperacao) {
            case VENDA -> {
                // Cliente entrega moeda estrangeira -> Instituição COMPRA usando compraBrl
                CotacaoMoeda cotacaoOrigem = cotacaoClient.obterCotacaoEmBrl(origem);
                taxaEfetiva = cotacaoOrigem.compraBrl();
                valorBrutoDestino = request.valor().multiply(cotacaoOrigem.compraBrl());
            }
            case COMPRA -> {
                // Cliente entrega BRL -> Instituição VENDE usando vendaBrl
                CotacaoMoeda cotacaoDestino = cotacaoClient.obterCotacaoEmBrl(destino);
                taxaEfetiva = BigDecimal.ONE.divide(cotacaoDestino.vendaBrl(), 6, RoundingMode.HALF_EVEN);
                valorBrutoDestino = request.valor().divide(cotacaoDestino.vendaBrl(), 6, RoundingMode.HALF_EVEN);
            }
            case ARBITRAGEM -> {
                // 1ª perna: Cliente entrega Estrangeira Origem -> Instituição COMPRA (compraBrl)
                CotacaoMoeda cotacaoOrigem = cotacaoClient.obterCotacaoEmBrl(origem);
                BigDecimal valorIntermediarioBrl = request.valor().multiply(cotacaoOrigem.compraBrl());

                // 2ª perna: Cliente compra Estrangeira Destino -> Instituição VENDE (vendaBrl)
                CotacaoMoeda cotacaoDestino = cotacaoClient.obterCotacaoEmBrl(destino);
                valorBrutoDestino = valorIntermediarioBrl.divide(cotacaoDestino.vendaBrl(), 6, RoundingMode.HALF_EVEN);
                taxaEfetiva = cotacaoOrigem.compraBrl().divide(cotacaoDestino.vendaBrl(), 6, RoundingMode.HALF_EVEN);
            }
            default -> throw new IllegalStateException("Tipo de operação inesperado: " + tipoOperacao);
        }

        BigDecimal iof = valorBrutoDestino.multiply(ALIQUOTA_IOF).setScale(2, RoundingMode.HALF_EVEN);
        BigDecimal valorLiquido = valorBrutoDestino.subtract(iof).setScale(2, RoundingMode.HALF_EVEN);
        LocalDateTime agora = LocalDateTime.now();

        OperacaoCambio operacao = new OperacaoCambio(
                origem, destino, tipoOperacao, request.valor(), taxaEfetiva, iof, valorLiquido, agora
        );
        OperacaoCambio operacaoSalva = repository.save(operacao);

        log.info("Conversão concluída: id={}, tipo={}, valorFinal={}",
                operacaoSalva.getId(), tipoOperacao, valorLiquido);

        return ConversaoResponse.fromEntity(operacaoSalva);
    }

    @Transactional(readOnly = true)
    public List<ConversaoResponse> listarHistorico() {
        log.debug("Consultando histórico completo de operações de câmbio");
        return repository.findAll(Sort.by(Sort.Direction.DESC, "dataHoraOperacao"))
                .stream()
                .map(ConversaoResponse::fromEntity)
                .toList();
    }
}
