package com.acai.loja.adicional.dto;

import java.math.BigDecimal;

public record AdicionalResponseDTO(
        Integer idAdicional,
        String nome,
        BigDecimal preco,
        Boolean ativo
) {
}
