package com.acai.loja.base.dto;

import java.math.BigDecimal;

public record BaseResponseDTO(
        Integer idBase,
        String nome,
        BigDecimal valorBase,
        Boolean ativo
) {
}
