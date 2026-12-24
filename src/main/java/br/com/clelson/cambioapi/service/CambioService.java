package br.com.clelson.cambioapi.service;

import br.com.clelson.cambioapi.client.CotacaoClient;
import br.com.clelson.cambioapi.client.CotacaoMoeda;
import br.com.clelson.cambioapi.config.CambioProperties;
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
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class CambioService {
    private record ResultadoOperacao(
            BigDecimal valorBrutoDestino,
            BigDecimal taxaEfetiva,
            BigDecimal iofEmMoedaNacional,
            BigDecimal valorLiquidoDestino
    ) {}

    private static final Logger log = LoggerFactory.getLogger(CambioService.class);

    private final CambioProperties properties;
    private final OperacaoCambioRepository repository;
    private final CotacaoClient cotacaoClient;
    private final Clock clock;

    public CambioService(Clock clock, CambioProperties properties, OperacaoCambioRepository repository, CotacaoClient cotacaoClient) {
        this.clock = clock;
        this.properties = properties;
        this.repository = repository;
        this.cotacaoClient = cotacaoClient;
    }

    @Transactional
    public ConversaoResponse calcularConversao(ConversaoRequest conversaoRequest) {
        String moedaOrigem = conversaoRequest.moedaOrigem().trim().toUpperCase(Locale.ROOT);
        String moedaDestino = conversaoRequest.moedaDestino().trim().toUpperCase(Locale.ROOT);
        TipoOperacao tipoOperacao = TipoOperacao.identificar(moedaOrigem, moedaDestino);

        log.info("Iniciando conversão: tipo={}, origem={}, destino={}, valorOriginal={}",
                tipoOperacao, moedaOrigem, moedaDestino, conversaoRequest.valor());

        ResultadoOperacao resultado = switch (tipoOperacao) {
            case VENDA -> comprarMoedaEstrangeira(moedaOrigem, conversaoRequest.valor());
            case COMPRA -> venderMoedaEstrangeira(moedaDestino, conversaoRequest.valor());
            case ARBITRAGEM -> calcularArbitragem(moedaOrigem, moedaDestino, conversaoRequest.valor());
        };

        OperacaoCambio operacao = new OperacaoCambio(
                moedaOrigem,
                moedaDestino,
                tipoOperacao,
                conversaoRequest.valor(),
                resultado.taxaEfetiva(),
                resultado.iofEmMoedaNacional(),
                resultado.valorLiquidoDestino(),
                LocalDateTime.now(clock)
        );

        OperacaoCambio operacaoSalva = repository.save(operacao);
        log.info("Conversão concluída: id={}, tipo={}, iofTotalMN={}, valorFinal={}",
                operacaoSalva.getId(), tipoOperacao, resultado.iofEmMoedaNacional(), resultado.valorLiquidoDestino());

        return ConversaoResponse.fromEntity(operacaoSalva);
    }

    // 1. Cliente vende ME -> Instituição COMPRA ME (usa ALIQUOTA_IOF_COMPRA_ME)
    private ResultadoOperacao comprarMoedaEstrangeira(String moedaEstrangeira, BigDecimal valorME) {
        CotacaoMoeda cotacao = cotacaoClient.obterCotacaoEmMoedaNacional(moedaEstrangeira);
        BigDecimal taxa = cotacao.compraME();

        BigDecimal valorBrutoMN = valorME.multiply(taxa);
        BigDecimal iofMN = calcularIof(valorBrutoMN, properties.iof().compraMe());
        BigDecimal valorLiquidoMN = valorBrutoMN.subtract(iofMN).setScale(2, RoundingMode.HALF_EVEN);

        return new ResultadoOperacao(valorBrutoMN, taxa, iofMN, valorLiquidoMN);
    }

    // 2. Cliente compra ME -> Instituição VENDE ME (usa ALIQUOTA_IOF_VENDA_ME)
    private ResultadoOperacao venderMoedaEstrangeira(String moedaEstrangeira, BigDecimal valorBrutoMN) {
        CotacaoMoeda cotacao = cotacaoClient.obterCotacaoEmMoedaNacional(moedaEstrangeira);
        BigDecimal taxa = BigDecimal.ONE.divide(cotacao.vendaME(), 8, RoundingMode.HALF_EVEN);

        BigDecimal iofMN = calcularIof(valorBrutoMN, properties.iof().vendaMe());
        BigDecimal valorLiquidoMN = valorBrutoMN.subtract(iofMN);

        BigDecimal valorBrutoME = valorBrutoMN.divide(cotacao.vendaME(), 8, RoundingMode.HALF_EVEN);
        BigDecimal valorLiquidoME = valorLiquidoMN.divide(cotacao.vendaME(), 2, RoundingMode.HALF_EVEN);

        return new ResultadoOperacao(valorBrutoME, taxa, iofMN, valorLiquidoME);
    }

    // 3. Arbitragem:
//    Perna 1: Instituição COMPRA ME origem -> gera MN líquido (descontado 1º IOF)
//    Perna 2: Instituição VENDE ME destino usando o MN líquido da Perna 1 -> gera ME destino líquido (descontado 2º IOF)
    private ResultadoOperacao calcularArbitragem(String moedaOrigem, String moedaDestino, BigDecimal valorOrigem) {
        ResultadoOperacao pernaCompra = comprarMoedaEstrangeira(moedaOrigem, valorOrigem);
        ResultadoOperacao pernaVenda = venderMoedaEstrangeira(moedaDestino, pernaCompra.valorLiquidoDestino());

        BigDecimal iofTotalMN = pernaCompra.iofEmMoedaNacional().add(pernaVenda.iofEmMoedaNacional());
        BigDecimal taxaEfetiva = pernaCompra.taxaEfetiva()
                .multiply(pernaVenda.taxaEfetiva())
                .setScale(6, RoundingMode.HALF_EVEN);

        return new ResultadoOperacao(
                pernaVenda.valorBrutoDestino(),
                taxaEfetiva,
                iofTotalMN,
                pernaVenda.valorLiquidoDestino()
        );
    }

    private BigDecimal calcularIof(BigDecimal baseMoedaNacional, BigDecimal aliquota) {
        return baseMoedaNacional.multiply(aliquota).setScale(2, RoundingMode.HALF_EVEN);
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
