package com.nexora.nexora.dto;

public record FornecedorResponse(

        Long id,
        String nome,
        String cnpj,
        String telefone,
        String email,
        String endereco,
        String observacoes

) {
}