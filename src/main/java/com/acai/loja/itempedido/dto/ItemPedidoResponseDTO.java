package com.acai.loja.itempedido.dto;

import java.math.BigDecimal;
import java.util.List;

public record ItemPedidoResponseDTO(
        Integer idItem,
        Integer idPedido,
        String nomeBase,
        String nomeTamanho,
        Integer quantidade,
        BigDecimal valorBase,
        BigDecimal valorTamanho,
        BigDecimal valorUnitario,
        BigDecimal valorTotal,
        List<String> adicionais
) {
}
