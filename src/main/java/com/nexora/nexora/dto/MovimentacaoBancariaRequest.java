
package com.nexora.nexora.dto;

import com.nexora.nexora.model.TipoMovimentacaoBancaria;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record MovimentacaoBancariaRequest(

        @NotNull(message = "A conta bancária é obrigatória")
        Long contaBancariaId,

        @NotNull(message = "O tipo de movimentação é obrigatório")
        TipoMovimentacaoBancaria tipo,

        @NotNull(message = "O valor é obrigatório")
        @DecimalMin(
                value = "0.01",
                message = "O valor deve ser maior que zero"
        )
        @Digits(integer = 13, fraction = 2)
        BigDecimal valor,

        @Size(max = 255)
        String descricao,

        @NotBlank(message = "A chave de idempotência é obrigatória")
        @Size(max = 100)
        String chaveIdempotencia

) {
}
