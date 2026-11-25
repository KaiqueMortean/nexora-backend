
package com.nexora.nexora.service;

import com.nexora.nexora.dto.RelatorioVendasResponse;
import com.nexora.nexora.exception.RegraNegocioException;
import com.nexora.nexora.model.FormaPagamento;
import com.nexora.nexora.model.StatusVenda;
import com.nexora.nexora.model.Venda;
import com.nexora.nexora.repository.VendaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import com.nexora.nexora.dto.ProdutoMaisVendidoResponse;
import com.nexora.nexora.dto.FaturamentoDiarioResponse;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

@Service
public class RelatorioService {

    private final VendaRepository vendaRepository;

    public RelatorioService(VendaRepository vendaRepository) {
        this.vendaRepository = vendaRepository;
    }

    @Transactional(readOnly = true)
    public RelatorioVendasResponse gerarRelatorioVendas(
            Long empresaId,
            LocalDate dataInicio,
            LocalDate dataFim
    ) {

        if (empresaId == null) {
            throw new RegraNegocioException(
                    "Empresa é obrigatória"
            );
        }

        if (dataInicio == null || dataFim == null) {
            throw new RegraNegocioException(
                    "As datas inicial e final são obrigatórias"
            );
        }

        if (dataInicio.isAfter(dataFim)) {
            throw new RegraNegocioException(
                    "A data inicial não pode ser posterior à data final"
            );
        }

        LocalDateTime inicio = dataInicio.atStartOfDay();

        // O limite é exclusivo para incluir o dia final inteiro.
        LocalDateTime fim = dataFim.plusDays(1).atStartOfDay();

        List<Venda> vendas = vendaRepository.buscarVendasPorPeriodo(
                empresaId,
                StatusVenda.ATIVA,
                inicio,
                fim
        );

        BigDecimal faturamentoTotal = BigDecimal.ZERO;
        BigDecimal totalDinheiro = BigDecimal.ZERO;
        BigDecimal totalPix = BigDecimal.ZERO;
        BigDecimal totalCartaoDebito = BigDecimal.ZERO;
        BigDecimal totalCartaoCredito = BigDecimal.ZERO;
        BigDecimal totalFiado = BigDecimal.ZERO;

        for (Venda venda : vendas) {

            BigDecimal valor = venda.getTotal();

            if (valor == null) {
                throw new RegraNegocioException(
                        "A venda #" + venda.getId() + " não possui valor total"
                );
            }

            faturamentoTotal = faturamentoTotal.add(valor);

            FormaPagamento forma = venda.getFormaPagamento();

            if (forma == null) {
                throw new RegraNegocioException(
                        "A venda #" + venda.getId() + " não possui forma de pagamento"
                );
            }

            switch (forma) {

                case DINHEIRO ->
                        totalDinheiro = totalDinheiro.add(valor);

                case PIX ->
                        totalPix = totalPix.add(valor);

                case CARTAO_DEBITO ->
                        totalCartaoDebito = totalCartaoDebito.add(valor);

                case CARTAO_CREDITO ->
                        totalCartaoCredito = totalCartaoCredito.add(valor);

                case FIADO ->
                        totalFiado = totalFiado.add(valor);
            }
        }

        long quantidadeVendas = vendas.size();

        BigDecimal ticketMedio = BigDecimal.ZERO;

        if (quantidadeVendas > 0) {
            ticketMedio = faturamentoTotal.divide(
                    BigDecimal.valueOf(quantidadeVendas),
                    2,
                    RoundingMode.HALF_UP
            );
        }

        return new RelatorioVendasResponse(
                faturamentoTotal,
                quantidadeVendas,
                ticketMedio,
                totalDinheiro,
                totalPix,
                totalCartaoDebito,
                totalCartaoCredito,
                totalFiado
        );
    }


    @Transactional(readOnly = true)
    public List<ProdutoMaisVendidoResponse> gerarRelatorioProdutosMaisVendidos(
            Long empresaId,
            LocalDate dataInicio,
            LocalDate dataFim
    ) {

        if (empresaId == null) {
            throw new RegraNegocioException(
                    "Empresa é obrigatória"
            );
        }

        if (dataInicio == null || dataFim == null) {
            throw new RegraNegocioException(
                    "As datas inicial e final são obrigatórias"
            );
        }

        if (dataInicio.isAfter(dataFim)) {
            throw new RegraNegocioException(
                    "A data inicial não pode ser posterior à data final"
            );
        }

        LocalDateTime inicio = dataInicio.atStartOfDay();

        LocalDateTime fim = dataFim.plusDays(1).atStartOfDay();

        return vendaRepository.buscarProdutosMaisVendidos(
                empresaId,
                StatusVenda.ATIVA,
                inicio,
                fim
        );
    }

    @Transactional(readOnly = true)
    public List<FaturamentoDiarioResponse> gerarFaturamentoDiario(
            Long empresaId,
            LocalDate dataInicio,
            LocalDate dataFim
    ) {

        if (empresaId == null) {
            throw new RegraNegocioException(
                    "Empresa é obrigatória"
            );
        }

        if (dataInicio == null || dataFim == null) {
            throw new RegraNegocioException(
                    "As datas inicial e final são obrigatórias"
            );
        }

        if (dataInicio.isAfter(dataFim)) {
            throw new RegraNegocioException(
                    "A data inicial não pode ser posterior à data final"
            );
        }

        LocalDateTime inicio = dataInicio.atStartOfDay();
        LocalDateTime fim = dataFim.plusDays(1).atStartOfDay();

        List<Venda> vendas = vendaRepository.buscarVendasPorPeriodo(
                empresaId,
                StatusVenda.ATIVA,
                inicio,
                fim
        );

        Map<LocalDate, BigDecimal> faturamentoPorDia =
                new HashMap<>();

        Map<LocalDate, Long> quantidadePorDia =
                new HashMap<>();

        // AGRUPAR VENDAS POR DIA

        for (Venda venda : vendas) {

            LocalDate dia = venda.getData().toLocalDate();

            faturamentoPorDia.merge(
                    dia,
                    venda.getTotal(),
                    BigDecimal::add
            );

            quantidadePorDia.merge(
                    dia,
                    1L,
                    Long::sum
            );
        }

        // MONTAR RELATORIO INCLUINDO DIAS SEM VENDAS

        List<FaturamentoDiarioResponse> resultado =
                new ArrayList<>();

        for (
                LocalDate dia = dataInicio;
                !dia.isAfter(dataFim);
                dia = dia.plusDays(1)
        ) {

            resultado.add(
                    new FaturamentoDiarioResponse(
                            dia,
                            faturamentoPorDia.getOrDefault(
                                    dia,
                                    BigDecimal.ZERO
                            ),
                            quantidadePorDia.getOrDefault(
                                    dia,
                                    0L
                            )
                    )
            );
        }

        return resultado;
    }


}
