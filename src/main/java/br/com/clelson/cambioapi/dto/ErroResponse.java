package br.com.clelson.cambioapi.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ErroResponse(
        int status,
        String erro,
        String mensagem,
        LocalDateTime timestamp,
        List<String> detalhes
) {
    // Construtor auxiliar para erros simples sem lista de detalhes
    public ErroResponse(int status, String erro, String mensagem) {
        this(status, erro, mensagem, LocalDateTime.now(), List.of());
    }
}
