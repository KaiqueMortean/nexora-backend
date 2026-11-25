
package com.nexora.nexora.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FaturamentoDiarioResponse(

        LocalDate data,
        BigDecimal faturamento,
        Long quantidadeVendas

) {
}
