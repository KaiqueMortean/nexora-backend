
package com.nexora.nexora.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record TransferenciaBancariaRequest(

        @NotNull(message = "A conta de origem é obrigatória")
        Long contaOrigemId,

        @NotNull(message = "A conta de destino é obrigatória")
        Long contaDestinoId,

        @NotNull(message = "O valor é obrigatório")
        @DecimalMin(
                value = "0.01",
                message = "O valor deve ser maior que zero"
        )
        @Digits(integer = 13, fraction = 2)
        BigDecimal valor,

        @Size(max = 255)
        String descricao,

        @NotNull(message = "A chave de idempotência é obrigatória")
        @jakarta.validation.constraints.NotBlank
        @Size(max = 100)
        String chaveIdempotencia

) {
}
