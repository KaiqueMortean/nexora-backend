
package com.nexora.nexora.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record FluxoCaixaResponse(

        LocalDate inicio,
        LocalDate fim,

        BigDecimal saldoInicial,
        BigDecimal totalEntradas,
        BigDecimal totalSaidas,
        BigDecimal resultadoPeriodo,
        BigDecimal saldoFinal,

        long quantidadeMovimentacoes,

        List<MovimentacaoFluxoCaixaResponse> movimentacoes

) {
}
