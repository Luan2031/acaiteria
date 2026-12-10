package com.acai.loja.pedido.controller;

import com.acai.loja.pedido.dto.PedidoRequestDTO;
import com.acai.loja.pedido.dto.PedidoResponseDTO;
import com.acai.loja.pedido.service.PedidoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/pedido")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PedidoController {

    private final PedidoService pedidoService;

    @GetMapping
    public ResponseEntity<List<PedidoResponseDTO>> listarTodos(
            @RequestParam(required = false) String status) {

        return ResponseEntity.ok(pedidoService.listarTodos(status));
    }

    @PostMapping("/criar")
    public ResponseEntity<PedidoResponseDTO> criarPedido() {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(pedidoService.criarPedido());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponseDTO> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(pedidoService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PedidoResponseDTO> atualizarStatus(
            @PathVariable Integer id,
            @Valid @RequestBody PedidoRequestDTO dto) {

        return ResponseEntity.ok(pedidoService.atualizarStatus(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deletarPorId(@PathVariable Integer id) {
        pedidoService.deletarPedidoPorId(id);

        return ResponseEntity.ok(Map.of("mensagem", "Pedido excluído com sucesso"));
    }
}
