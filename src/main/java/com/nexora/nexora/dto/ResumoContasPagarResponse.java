
package com.nexora.nexora.dto;

import java.math.BigDecimal;

public record ResumoContasPagarResponse(

        BigDecimal totalPendente,

        BigDecimal totalVencido,

        BigDecimal totalPago,

        BigDecimal totalCancelado,

        BigDecimal totalEmAberto,

        long quantidadePendente,

        long quantidadeVencida,

        long quantidadePaga,

        long quantidadeCancelada

) {
}
