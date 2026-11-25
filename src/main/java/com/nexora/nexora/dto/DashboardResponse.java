
package com.nexora.nexora.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse(

        // INDICADORES DE VENDAS

        BigDecimal faturamentoTotal,
        Long quantidadeVendas,
        BigDecimal ticketMedio,
        Long unidadesVendidas,

        // FORMAS DE PAGAMENTO

        BigDecimal totalDinheiro,
        BigDecimal totalPix,
        BigDecimal totalCartaoDebito,
        BigDecimal totalCartaoCredito,
        BigDecimal totalFiado,

        // PRODUTOS MAIS VENDIDOS

        List<ProdutoMaisVendidoResponse> produtosMaisVendidos,

        // FATURAMENTO DIÁRIO

        List<FaturamentoDiarioResponse> faturamentoDiario,

        // RESUMO DE CONTAS A PAGAR

        ResumoContasPagarResponse contasPagar

) {
}
