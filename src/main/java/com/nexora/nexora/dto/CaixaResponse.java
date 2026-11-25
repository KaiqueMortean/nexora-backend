
package com.nexora.nexora.dto;

import com.nexora.nexora.model.StatusCaixa;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CaixaResponse(

        Long id,
        LocalDateTime dataAbertura,
        LocalDateTime dataFechamento,
        BigDecimal saldoInicial,
        BigDecimal saldoFinal,
        StatusCaixa status,
        Long empresaId,
        Long usuarioId

) {
}
