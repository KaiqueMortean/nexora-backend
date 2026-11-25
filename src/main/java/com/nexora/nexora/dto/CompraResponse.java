package com.nexora.nexora.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CompraResponse(

        Long id,

        String fornecedor,

        LocalDateTime data,

        BigDecimal valorTotal

) {
}