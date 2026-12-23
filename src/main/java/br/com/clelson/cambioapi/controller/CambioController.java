package br.com.clelson.cambioapi.controller;

import br.com.clelson.cambioapi.dto.ConversaoRequest;
import br.com.clelson.cambioapi.dto.ConversaoResponse;
import br.com.clelson.cambioapi.dto.ErroResponse;
import br.com.clelson.cambioapi.service.CambioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cambio")
@Tag(name = "Câmbio", description = "Operações de conversão de moedas (Compra, Venda e Arbitragem) e consulta de histórico")
public class CambioController {
    private final CambioService cambioService;

    public CambioController(CambioService cambioService) {
        this.cambioService = cambioService;
    }

    @Operation(
            summary = "Converter moedas",
            description = "Realiza operação de Venda (Estrangeira -> BRL), Compra (BRL -> Estrangeira) ou Arbitragem (Estrangeira -> BRL -> Estrangeira), calculando o IOF e registrando no histórico."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Conversão realizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos ou par de moedas não permitido",
                    content = @Content(schema = @Schema(implementation = ErroResponse.class))),
            @ApiResponse(responseCode = "503", description = "Serviço externo de cotações indisponível",
                    content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    })
    @PostMapping("/converter")
    public ResponseEntity<ConversaoResponse> converter(@RequestBody @Valid ConversaoRequest request) {
        ConversaoResponse response = cambioService.calcularConversao(request);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Listar histórico de operações",
            description = "Retorna todas as operações de câmbio registradas, ordenadas da mais recente para a mais antiga."
    )
    @ApiResponse(responseCode = "200", description = "Histórico recuperado com sucesso")
    @GetMapping("/historico")
    public ResponseEntity<List<ConversaoResponse>> listarHistorico() {
        return ResponseEntity.ok(cambioService.listarHistorico());
    }
}
