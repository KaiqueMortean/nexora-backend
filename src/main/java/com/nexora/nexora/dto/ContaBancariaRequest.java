
package com.nexora.nexora.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ContaBancariaRequest(

        @NotBlank(message = "O nome da conta é obrigatório")
        @Size(max = 100)
        String nome,

        @NotBlank(message = "O banco é obrigatório")
        @Size(max = 100)
        String banco,

        @Size(max = 20)
        String agencia,

        @Size(max = 30)
        String numeroConta,

        @NotNull(message = "O saldo inicial é obrigatório")
        @DecimalMin(
                value = "0.00",
                message = "O saldo inicial não pode ser negativo"
        )
        @Digits(integer = 13, fraction = 2)
        BigDecimal saldoInicial

) {
}
