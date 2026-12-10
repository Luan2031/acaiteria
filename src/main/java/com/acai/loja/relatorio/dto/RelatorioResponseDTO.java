package com.acai.loja.relatorio.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public record RelatorioResponseDTO(
        LocalDate inicio,
        LocalDate fim,
        long quantidadePedidos,
        BigDecimal faturamentoTotal,
        BigDecimal ticketMedio,
        Map<String, BigDecimal> porFormaPagamento
) {
}
