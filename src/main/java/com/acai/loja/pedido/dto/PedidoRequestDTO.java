package com.acai.loja.pedido.dto;

import jakarta.validation.constraints.NotBlank;

/** Usado para alterar o status (ex.: "cancelado"). O valor total é sempre calculado pelo sistema. */
public record PedidoRequestDTO(
        @NotBlank(message = "O status é obrigatório")
        String status
) {
}
