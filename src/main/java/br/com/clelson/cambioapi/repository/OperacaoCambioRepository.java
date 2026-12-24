package br.com.clelson.cambioapi.repository;

import br.com.clelson.cambioapi.model.OperacaoCambio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OperacaoCambioRepository extends JpaRepository<OperacaoCambio, Long> {
    // O Spring gera o SQL automaticamente: SELECT * FROM operacoes_cambio WHERE moeda_origem = ?
    List<OperacaoCambio> findByMoedaOrigem(String moedaOrigem);
    List<OperacaoCambio> findByMoedaDestino(String moedaDestino);
}
