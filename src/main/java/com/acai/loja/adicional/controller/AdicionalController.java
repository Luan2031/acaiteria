package com.acai.loja.adicional.controller;

import com.acai.loja.adicional.dto.AdicionalRequestDTO;
import com.acai.loja.adicional.dto.AdicionalResponseDTO;
import com.acai.loja.adicional.service.AdicionalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/adicional")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdicionalController {

    private final AdicionalService adicionalService;

    @GetMapping
    public ResponseEntity<List<AdicionalResponseDTO>> listarTodos() {

        List<AdicionalResponseDTO> adicionais =
                adicionalService.listarTodos();

        return ResponseEntity.ok(adicionais);
    }

    @PostMapping("/criar")
    public ResponseEntity<AdicionalResponseDTO> cadastrarAdicional(
            @Valid @RequestBody AdicionalRequestDTO dto) {

        AdicionalResponseDTO adicionalSalvo =
                adicionalService.criarAdicional(dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adicionalSalvo);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletarPorId(
            @PathVariable Integer id) {

        boolean adicionalExiste =
                adicionalService.deletarAdicionalPorId(id);

        if (adicionalExiste) {
            return ResponseEntity.ok(
                    Map.of("mensagem", "Adicional excluído com sucesso")
            );
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("mensagem", "Adicional não existe"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(
            @PathVariable Integer id) {

        Optional<AdicionalResponseDTO> adicional =
                adicionalService.buscarPorId(id);

        if (adicional.isPresent()) {
            return ResponseEntity.ok(adicional.get());
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("mensagem", "Adicional não encontrado"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizarAdicional(
            @PathVariable Integer id,
            @Valid @RequestBody AdicionalRequestDTO adicionalDTO) {

        AdicionalResponseDTO adicional =
                adicionalService.atualizarAdicional(id, adicionalDTO);

        if (adicional != null) {
            return ResponseEntity.ok(adicional);
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("mensagem", "Adicional não encontrado"));
    }
}