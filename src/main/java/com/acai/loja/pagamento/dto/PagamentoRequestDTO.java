package com.acai.loja.pagamento.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PagamentoRequestDTO(
        @NotNull(message = "O pedido é obrigatório")
        Integer idPedido,

        @NotBlank(message = "A forma de pagamento é obrigatória (dinheiro, pix ou cartao)")
        String formaPagamento
) {
}
