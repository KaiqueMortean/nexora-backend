
package com.nexora.nexora.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransferenciaBancariaResponse(

        String transferenciaId,

        Long contaOrigemId,

        Long contaDestinoId,

        BigDecimal valor,

        String descricao,

        LocalDateTime data,

        Long movimentacaoSaidaId,

        Long movimentacaoEntradaId,

        BigDecimal saldoOrigemAtual,

        BigDecimal saldoDestinoAtual

) {
}
