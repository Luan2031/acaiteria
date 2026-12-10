package com.acai.loja.itempedido.dto;

import jakarta.validation.constraints.Positive;

import java.util.List;

/**
 * Na criação, idPedido, idBase e idTamanho são obrigatórios.
 * Na atualização (PUT) todos os campos são opcionais; só o que for enviado é alterado.
 */
public record ItemPedidoRequestDTO(
        Integer idPedido,
        Integer idBase,
        Integer idTamanho,

        @Positive(message = "A quantidade deve ser maior que zero")
        Integer quantidade,

        List<Integer> idsAdicionais
) {
}
