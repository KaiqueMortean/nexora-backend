package com.nexora.nexora.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CompraRequest(

        @NotNull(message = "Fornecedor obrigatório")
        Long fornecedorId,


        @NotEmpty(message = "Adicione pelo menos um produto")
        List<ItemCompraRequest> itens

) {
}