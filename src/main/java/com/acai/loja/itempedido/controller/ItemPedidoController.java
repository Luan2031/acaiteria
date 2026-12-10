package com.acai.loja.itempedido.controller;

import com.acai.loja.itempedido.dto.ItemPedidoRequestDTO;
import com.acai.loja.itempedido.dto.ItemPedidoResponseDTO;
import com.acai.loja.itempedido.service.ItemPedidoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/item-pedido")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ItemPedidoController {

    private final ItemPedidoService itemPedidoService;

    @GetMapping
    public ResponseEntity<List<ItemPedidoResponseDTO>> listar(
            @RequestParam(required = false) Integer idPedido) {

        return ResponseEntity.ok(itemPedidoService.listar(idPedido));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ItemPedidoResponseDTO> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(itemPedidoService.buscarPorId(id));
    }

    @PostMapping("/criar")
    public ResponseEntity<ItemPedidoResponseDTO> criar(
            @Valid @RequestBody ItemPedidoRequestDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(itemPedidoService.criar(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ItemPedidoResponseDTO> atualizar(
            @PathVariable Integer id,
            @Valid @RequestBody ItemPedidoRequestDTO dto) {

        return ResponseEntity.ok(itemPedidoService.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deletar(@PathVariable Integer id) {
        itemPedidoService.deletar(id);

        return ResponseEntity.ok(Map.of("mensagem", "Item excluído com sucesso"));
    }
}
