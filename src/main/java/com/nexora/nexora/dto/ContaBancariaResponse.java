
package com.nexora.nexora.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ContaBancariaResponse(

        Long id,
        String nome,
        String banco,
        String agencia,
        String numeroConta,
        BigDecimal saldoInicial,
        LocalDateTime dataCadastro,
        Boolean ativa,
        Long empresaId

) {
}
