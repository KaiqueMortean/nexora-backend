
package com.nexora.nexora.dto;

import com.nexora.nexora.model.StatusContaPagar;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ContaPagarResponse(

        Long id,
        String descricao,
        BigDecimal valor,

        LocalDate dataVencimento,
        LocalDateTime dataCadastro,
        LocalDateTime dataPagamento,

        StatusContaPagar status,

        String categoria,
        String fornecedor,

        Long empresaId,
        Long usuarioId

) {
}
