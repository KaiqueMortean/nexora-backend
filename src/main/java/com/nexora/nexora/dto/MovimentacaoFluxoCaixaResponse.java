
package com.nexora.nexora.dto;

import com.nexora.nexora.model.TipoMovimentacaoCaixa;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MovimentacaoFluxoCaixaResponse(

        Long id,
        LocalDateTime data,
        TipoMovimentacaoCaixa tipo,
        String descricao,
        BigDecimal valor,
        Long caixaId

) {
}
