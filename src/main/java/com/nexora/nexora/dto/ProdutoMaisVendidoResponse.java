
package com.nexora.nexora.dto;

import java.math.BigDecimal;

public record ProdutoMaisVendidoResponse(

        Long produtoId,
        String nomeProduto,
        Long quantidadeVendida,
        BigDecimal faturamentoTotal

) {
}
