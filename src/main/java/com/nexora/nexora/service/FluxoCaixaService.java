
package com.nexora.nexora.service;

import com.nexora.nexora.dto.FluxoCaixaResponse;
import com.nexora.nexora.dto.MovimentacaoFluxoCaixaResponse;
import com.nexora.nexora.exception.RegraNegocioException;
import com.nexora.nexora.model.MovimentacaoCaixa;
import com.nexora.nexora.model.TipoMovimentacaoCaixa;
import com.nexora.nexora.repository.CaixaRepository;
import com.nexora.nexora.repository.MovimentacaoCaixaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class FluxoCaixaService {

    private final MovimentacaoCaixaRepository movimentacaoRepository;
    private final CaixaRepository caixaRepository;

    public FluxoCaixaService(
            MovimentacaoCaixaRepository movimentacaoRepository,
            CaixaRepository caixaRepository
    ) {
        this.movimentacaoRepository = movimentacaoRepository;
        this.caixaRepository = caixaRepository;
    }

    @Transactional(readOnly = true)
    public FluxoCaixaResponse gerarRelatorio(
            Long empresaId,
            LocalDate inicio,
            LocalDate fim
    ) {

        // 1. VALIDAR PARÂMETROS

        if (empresaId == null) {
            throw new RegraNegocioException(
                    "Empresa é obrigatória"
            );
        }

        if (inicio == null || fim == null) {
            throw new RegraNegocioException(
                    "As datas são obrigatórias"
            );
        }

        if (inicio.isAfter(fim)) {
            throw new RegraNegocioException(
                    "A data inicial não pode ser posterior à final"
            );
        }

        LocalDateTime dataInicio = inicio.atStartOfDay();
        LocalDateTime dataFimExclusivo =
                fim.plusDays(1).atStartOfDay();

        // 2. CONSULTAR MOVIMENTAÇÕES DO PERÍODO

        List<MovimentacaoCaixa> movimentacoes =
                movimentacaoRepository.buscarPorEmpresaEPeriodo(
                        empresaId,
                        dataInicio,
                        dataFimExclusivo
                );

        // 3. CALCULAR ENTRADAS E SAÍDAS

        BigDecimal totalEntradas = BigDecimal.ZERO;
        BigDecimal totalSaidas = BigDecimal.ZERO;

        for (MovimentacaoCaixa movimentacao : movimentacoes) {

            if (ehEntrada(movimentacao.getTipo())) {
                totalEntradas = totalEntradas.add(
                        movimentacao.getValor()
                );
            } else {
                totalSaidas = totalSaidas.add(
                        movimentacao.getValor()
                );
            }
        }

        BigDecimal resultadoPeriodo =
                totalEntradas.subtract(totalSaidas);

        // 4. PREPARAR HISTÓRICO

        List<MovimentacaoFluxoCaixaResponse> historico =
                movimentacoes.stream()
                        .map(m -> new MovimentacaoFluxoCaixaResponse(
                                m.getId(),
                                m.getData(),
                                m.getTipo(),
                                m.getDescricao(),
                                m.getValor(),
                                m.getCaixa().getId()
                        ))
                        .toList();

        // 5. SALDOS DE ABERTURA
        // Mantidos separados das receitas operacionais.

        BigDecimal saldoInicial = BigDecimal.ZERO;

        // Para um saldo consolidado confiável,
        // ainda precisamos definir como o dinheiro
        // passa de um caixa fechado para o próximo.
        //
        // Não somamos saldos de abertura porque isso
        // poderia contar o mesmo dinheiro várias vezes.

        BigDecimal saldoFinal = saldoInicial.add(
                resultadoPeriodo
        );

        return new FluxoCaixaResponse(
                inicio,
                fim,
                saldoInicial,
                totalEntradas,
                totalSaidas,
                resultadoPeriodo,
                saldoFinal,
                historico.size(),
                historico
        );
    }

    private boolean ehEntrada(TipoMovimentacaoCaixa tipo) {

        return switch (tipo) {
            case VENDA, RECEBIMENTO, ENTRADA, SUPRIMENTO -> true;
            case SAIDA, SANGRIA, ESTORNO_VENDA -> false;
        };
    }
}
