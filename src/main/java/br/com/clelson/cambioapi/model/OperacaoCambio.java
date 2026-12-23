package br.com.clelson.cambioapi.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "operacoes_cambio")
public class OperacaoCambio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 3)
    private String moedaOrigem;

    @Column(nullable = false, length = 3)
    private String moedaDestino;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoOperacao tipoOperacao;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valorOriginal;

    @Column(nullable = false, precision = 12, scale = 6)
    private BigDecimal taxaAplicada;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal iofCalculado;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valorFinal;

    @Column(nullable = false)
    private LocalDateTime dataHoraOperacao;

    public OperacaoCambio() {}

    public OperacaoCambio(String moedaOrigem, String moedaDestino, TipoOperacao tipoOperacao,
                          BigDecimal valorOriginal, BigDecimal taxaAplicada, BigDecimal iofCalculado,
                          BigDecimal valorFinal, LocalDateTime dataHoraOperacao) {
        this.moedaOrigem = moedaOrigem;
        this.moedaDestino = moedaDestino;
        this.tipoOperacao = tipoOperacao;
        this.valorOriginal = valorOriginal;
        this.taxaAplicada = taxaAplicada;
        this.iofCalculado = iofCalculado;
        this.valorFinal = valorFinal;
        this.dataHoraOperacao = dataHoraOperacao;
    }

    public Long getId() { return id; }
    public String getMoedaOrigem() { return moedaOrigem; }
    public String getMoedaDestino() { return moedaDestino; }
    public TipoOperacao getTipoOperacao() { return tipoOperacao; }
    public BigDecimal getValorOriginal() { return valorOriginal; }
    public BigDecimal getTaxaAplicada() { return taxaAplicada; }
    public BigDecimal getIofCalculado() { return iofCalculado; }
    public BigDecimal getValorFinal() { return valorFinal; }
    public LocalDateTime getDataHoraOperacao() { return dataHoraOperacao; }
}
