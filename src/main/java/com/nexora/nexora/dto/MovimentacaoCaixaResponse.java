
package com.nexora.nexora.dto;

import com.nexora.nexora.model.TipoMovimentacaoCaixa;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MovimentacaoCaixaResponse(

        Long id,
        LocalDateTime data,
        BigDecimal valor,
        TipoMovimentacaoCaixa tipo,
        String descricao,
        Long caixaId,
        Long usuarioId

) {
}
