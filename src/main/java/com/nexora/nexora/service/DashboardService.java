
package com.nexora.nexora.service;

import com.nexora.nexora.dto.DashboardResponse;
import com.nexora.nexora.dto.FaturamentoDiarioResponse;
import com.nexora.nexora.dto.ProdutoMaisVendidoResponse;
import com.nexora.nexora.dto.RelatorioVendasResponse;
import com.nexora.nexora.dto.ResumoContasPagarResponse;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class DashboardService {

    private final RelatorioService relatorioService;
    private final ContaPagarService contaPagarService;

    public DashboardService(
            RelatorioService relatorioService,
            ContaPagarService contaPagarService
    ) {
        this.relatorioService = relatorioService;
        this.contaPagarService = contaPagarService;
    }

    @Transactional(readOnly = true)
    public DashboardResponse gerarDashboard(
            Long empresaId,
            LocalDate inicio,
            LocalDate fim
    ) {

        // 1. RELATÓRIO DE VENDAS

        RelatorioVendasResponse vendas =
                relatorioService.gerarRelatorioVendas(
                        empresaId,
                        inicio,
                        fim
                );

        // 2. PRODUTOS MAIS VENDIDOS

        List<ProdutoMaisVendidoResponse> produtos =
                relatorioService.gerarRelatorioProdutosMaisVendidos(
                        empresaId,
                        inicio,
                        fim
                );

        // 3. TOTAL DE UNIDADES VENDIDAS

        long unidadesVendidas = produtos.stream()
                .mapToLong(
                        ProdutoMaisVendidoResponse::quantidadeVendida
                )
                .sum();

        // 4. FATURAMENTO DIÁRIO

        List<FaturamentoDiarioResponse> faturamentoDiario =
                relatorioService.gerarFaturamentoDiario(
                        empresaId,
                        inicio,
                        fim
                );

        // 5. RESUMO DE CONTAS A PAGAR

        ResumoContasPagarResponse contasPagar =
                contaPagarService.obterResumo(empresaId);

        // 6. MONTAR DASHBOARD COMPLETO

        return new DashboardResponse(
                vendas.faturamentoTotal(),
                vendas.quantidadeVendas(),
                vendas.ticketMedio(),
                unidadesVendidas,

                vendas.totalDinheiro(),
                vendas.totalPix(),
                vendas.totalCartaoDebito(),
                vendas.totalCartaoCredito(),
                vendas.totalFiado(),

                produtos,
                faturamentoDiario,

                contasPagar
        );
    }
}

