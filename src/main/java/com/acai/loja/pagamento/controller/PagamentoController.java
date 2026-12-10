package com.acai.loja.pagamento.controller;

import com.acai.loja.pagamento.dto.PagamentoRequestDTO;
import com.acai.loja.pagamento.dto.PagamentoResponseDTO;
import com.acai.loja.pagamento.service.PagamentoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/pagamento")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PagamentoController {

    private final PagamentoService pagamentoService;

    @GetMapping
    public ResponseEntity<List<PagamentoResponseDTO>> listarTodos() {
        return ResponseEntity.ok(pagamentoService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PagamentoResponseDTO> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(pagamentoService.buscarPorId(id));
    }

    @PostMapping("/criar")
    public ResponseEntity<PagamentoResponseDTO> registrar(
            @Valid @RequestBody PagamentoRequestDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(pagamentoService.registrarPagamento(dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> estornar(@PathVariable Integer id) {
        pagamentoService.estornarPagamento(id);

        return ResponseEntity.ok(
                Map.of("mensagem", "Pagamento estornado e pedido reaberto"));
    }
}
