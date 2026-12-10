package com.acai.loja.relatorio.controller;

import com.acai.loja.relatorio.dto.FaturamentoDiarioDTO;
import com.acai.loja.relatorio.dto.RelatorioResponseDTO;
import com.acai.loja.relatorio.service.RelatorioService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/relatorio")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RelatorioController {

    private final RelatorioService relatorioService;

    @GetMapping("/faturamento")
    public ResponseEntity<RelatorioResponseDTO> faturamento(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {

        LocalDate hoje = LocalDate.now();

        return ResponseEntity.ok(relatorioService.faturamentoPorPeriodo(
                inicio != null ? inicio : hoje,
                fim != null ? fim : (inicio != null ? inicio : hoje)));
    }

    @GetMapping("/faturamento-diario")
    public ResponseEntity<List<FaturamentoDiarioDTO>> faturamentoDiario(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {

        return ResponseEntity.ok(relatorioService.faturamentoDiario(inicio, fim));
    }
}
