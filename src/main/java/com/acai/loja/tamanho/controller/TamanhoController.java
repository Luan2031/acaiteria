package com.acai.loja.tamanho.controller;

import com.acai.loja.tamanho.dto.TamanhoRequestDTO;
import com.acai.loja.tamanho.dto.TamanhoResponseDTO;
import com.acai.loja.tamanho.service.TamanhoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/tamanho")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TamanhoController {

    private final TamanhoService tamanhoService;

    @GetMapping
    public ResponseEntity<List<TamanhoResponseDTO>> listarTodos() {
        return ResponseEntity.ok(tamanhoService.listarTodos());
    }

    @PostMapping("/criar")
    public ResponseEntity<TamanhoResponseDTO> cadastrarTamanho(
            @Valid @RequestBody TamanhoRequestDTO dto) {

        TamanhoResponseDTO tamanho = tamanhoService.criarTamanho(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(tamanho);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletarPorId(@PathVariable Integer id) {

        if (tamanhoService.deletarTamanhoPorId(id)) {
            return ResponseEntity.ok(
                    Map.of("mensagem", "Tamanho excluído com sucesso")
            );
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("mensagem", "Tamanho não encontrado"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Integer id) {

        Optional<TamanhoResponseDTO> tamanho =
                tamanhoService.buscarPorId(id);

        if (tamanho.isPresent()) {
            return ResponseEntity.ok(tamanho.get());
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("mensagem", "Tamanho não encontrado"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizarTamanho(
            @PathVariable Integer id,
            @Valid @RequestBody TamanhoRequestDTO dto) {

        TamanhoResponseDTO tamanho =
                tamanhoService.atualizarTamanho(id, dto);

        if (tamanho != null) {
            return ResponseEntity.ok(tamanho);
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("mensagem", "Tamanho não encontrado"));
    }
}
