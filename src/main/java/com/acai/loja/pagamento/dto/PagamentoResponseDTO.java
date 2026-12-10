package com.acai.loja.pagamento.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagamentoResponseDTO(
        Integer idPagamento,
        Integer idPedido,
        String formaPagamento,
        BigDecimal valorPago,
        LocalDateTime dataPagamento
) {
}
