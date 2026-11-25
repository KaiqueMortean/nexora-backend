
package com.nexora.nexora.dto;

import java.math.BigDecimal;

public record RelatorioVendasResponse(

        BigDecimal faturamentoTotal,
        Long quantidadeVendas,
        BigDecimal ticketMedio,

        BigDecimal totalDinheiro,
        BigDecimal totalPix,
        BigDecimal totalCartaoDebito,
        BigDecimal totalCartaoCredito,
        BigDecimal totalFiado

) {
}
