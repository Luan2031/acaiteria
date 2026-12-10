package com.acai.loja.pedido.dto;

import com.acai.loja.itempedido.dto.ItemPedidoResponseDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponseDTO(
        Integer idPedido,
        LocalDateTime dataPedido,
        BigDecimal valorTotal,
        String status,
        String formaPagamento,
        List<ItemPedidoResponseDTO> itens
) {
}
