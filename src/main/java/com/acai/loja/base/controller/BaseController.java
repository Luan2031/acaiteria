package com.acai.loja.base.controller;

import com.acai.loja.base.dto.BaseRequestDTO;
import com.acai.loja.base.dto.BaseResponseDTO;
import com.acai.loja.base.service.BaseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/base")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class BaseController {

    private final BaseService baseService;

    @GetMapping
    public ResponseEntity<List<BaseResponseDTO>> listarTodos() {
        return ResponseEntity.ok(baseService.listarTodos());
    }

    @PostMapping("/criar")
    public ResponseEntity<BaseResponseDTO> cadastrarBase(
            @Valid @RequestBody BaseRequestDTO dto) {

        BaseResponseDTO base = baseService.criarBase(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(base);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletarPorId(@PathVariable Integer id) {

        if (baseService.deletarBasePorId(id)) {
            return ResponseEntity.ok(
                    Map.of("mensagem", "Base excluída com sucesso")
            );
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("mensagem", "Base não encontrada"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Integer id) {

        Optional<BaseResponseDTO> base = baseService.buscarPorId(id);

        if (base.isPresent()) {
            return ResponseEntity.ok(base.get());
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("mensagem", "Base não encontrada"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizarBase(
            @PathVariable Integer id,
            @Valid @RequestBody BaseRequestDTO dto) {

        BaseResponseDTO base = baseService.atualizarBase(id, dto);

        if (base != null) {
            return ResponseEntity.ok(base);
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("mensagem", "Base não encontrada"));
    }
}