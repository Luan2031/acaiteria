package com.acai.loja.relatorio.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FaturamentoDiarioDTO(
        LocalDate data,
        long quantidadePedidos,
        BigDecimal faturamentoTotal
) {
}
