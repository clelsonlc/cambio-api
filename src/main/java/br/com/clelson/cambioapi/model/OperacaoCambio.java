package br.com.clelson.cambioapi.model;

import jakarta.persistence.*;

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

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valorOriginal;

    @Column(nullable = false, precision = 10, scale = 4)
    private BigDecimal taxaAplicada;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal iofCalculado;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valorFinal;

    @Column(nullable = false)
    private LocalDateTime dataHoraOperacao;

    // Construtor vazio obrigatório para o JPA
    public OperacaoCambio() {}

    public OperacaoCambio(String moedaOrigem, String moedaDestino, BigDecimal valorOriginal,
                          BigDecimal taxaAplicada, BigDecimal iofCalculado, BigDecimal valorFinal,
                          LocalDateTime dataHoraOperacao) {
        this.moedaOrigem = moedaOrigem;
        this.moedaDestino = moedaDestino;
        this.valorOriginal = valorOriginal;
        this.taxaAplicada = taxaAplicada;
        this.iofCalculado = iofCalculado;
        this.valorFinal = valorFinal;
        this.dataHoraOperacao = dataHoraOperacao;
    }

    // Getters
    public Long getId() { return id; }
    public String getMoedaOrigem() { return moedaOrigem; }
    public String getMoedaDestino() { return moedaDestino; }
    public BigDecimal getValorOriginal() { return valorOriginal; }
    public BigDecimal getTaxaAplicada() { return taxaAplicada; }
    public BigDecimal getIofCalculado() { return iofCalculado; }
    public BigDecimal getValorFinal() { return valorFinal; }
    public LocalDateTime getDataHoraOperacao() { return dataHoraOperacao; }
}
