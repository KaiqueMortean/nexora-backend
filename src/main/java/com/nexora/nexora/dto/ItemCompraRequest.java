package com.nexora.nexora.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record ItemCompraRequest(

        @NotNull(message = "Produto obrigatório")
        Long produtoId,

        @NotNull(message = "Quantidade obrigatória")
        @Positive(message = "Quantidade deve ser maior que zero")
        Integer quantidade,

        @NotNull(message = "Valor obrigatório")
        @Positive(message = "Valor deve ser maior que zero")
        BigDecimal valorUnitario

) {
}