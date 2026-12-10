package com.acai.loja.base.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record BaseRequestDTO(
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 50, message = "O nome deve ter no máximo 50 caracteres")
        String nome,

        @NotNull(message = "O valor da base é obrigatório")
        @PositiveOrZero(message = "O valor da base não pode ser negativo")
        BigDecimal valorBase,

        Boolean ativo
) {
}
