package com.nexora.nexora.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FornecedorRequest(

        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 150)
        String nome,

        @Size(max = 20)
        String cnpj,

        @Size(max = 20)
        String telefone,

        @Email(message = "Email inválido")
        @Size(max = 150)
        String email,

        @Size(max = 255)
        String endereco,

        @Size(max = 500)
        String observacoes

) {
}