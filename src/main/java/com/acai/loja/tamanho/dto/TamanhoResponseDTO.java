package com.acai.loja.tamanho.dto;

import java.math.BigDecimal;

public record TamanhoResponseDTO(
        Integer idTamanho,
        String nome,
        Integer volumeMl,
        BigDecimal preco,
        Boolean ativo
) {
}
