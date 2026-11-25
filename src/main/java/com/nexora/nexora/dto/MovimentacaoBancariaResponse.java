
package com.nexora.nexora.dto;

import com.nexora.nexora.model.TipoMovimentacaoBancaria;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MovimentacaoBancariaResponse(

        Long id,
        LocalDateTime data,
        TipoMovimentacaoBancaria tipo,
        String descricao,
        BigDecimal valor,
        Long contaBancariaId,
        Long empresaId,
        Long usuarioId,
        String transferenciaId

) {
}
