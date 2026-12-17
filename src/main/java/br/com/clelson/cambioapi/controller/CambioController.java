package br.com.clelson.cambioapi.controller;

import br.com.clelson.cambioapi.dto.ConversaoRequest;
import br.com.clelson.cambioapi.dto.ConversaoResponse;
import br.com.clelson.cambioapi.model.OperacaoCambio;
import br.com.clelson.cambioapi.service.CambioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cambio")
public class CambioController {

    private final CambioService cambioService;

    // Injeção de dependência via construtor (padrão recomendado pelo Spring)
    public CambioController(CambioService cambioService) {
        this.cambioService = cambioService;
    }

    @PostMapping("/converter")
    public ResponseEntity<ConversaoResponse> converter(@RequestBody @Valid ConversaoRequest request) {
        ConversaoResponse response = cambioService.calcularConversao(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/historico")
    public ResponseEntity<List<OperacaoCambio>> listarHistorico() {
        return ResponseEntity.ok(cambioService.listarHistorico());
    }
}
