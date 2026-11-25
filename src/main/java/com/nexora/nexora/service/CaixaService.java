
package com.nexora.nexora.service;

import com.nexora.nexora.exception.RegraNegocioException;
import com.nexora.nexora.model.Caixa;
import com.nexora.nexora.model.Empresa;
import com.nexora.nexora.model.StatusCaixa;
import com.nexora.nexora.model.Usuario;
import com.nexora.nexora.model.MovimentacaoCaixa;

import com.nexora.nexora.repository.CaixaRepository;
import com.nexora.nexora.repository.MovimentacaoCaixaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CaixaService {

    private final CaixaRepository caixaRepository;
    private final MovimentacaoCaixaRepository movimentacaoRepository;

    public CaixaService(
            CaixaRepository caixaRepository,
            MovimentacaoCaixaRepository movimentacaoRepository
    ) {
        this.caixaRepository = caixaRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }

    public Caixa abrir(
            BigDecimal saldoInicial,
            Empresa empresa,
            Usuario usuario
    ) {

        boolean possuiCaixaAberto = caixaRepository
                .findByEmpresaIdAndStatus(
                        empresa.getId(),
                        StatusCaixa.ABERTO
                )
                .isPresent();

        if (possuiCaixaAberto) {
            throw new RegraNegocioException(
                    "Já existe um caixa aberto"
            );
        }

        if (saldoInicial == null) {
            throw new RegraNegocioException(
                    "Saldo inicial é obrigatório"
            );
        }

        if (saldoInicial.compareTo(BigDecimal.ZERO) < 0) {
            throw new RegraNegocioException(
                    "Saldo inicial não pode ser negativo"
            );
        }

        Caixa caixa = new Caixa();

        caixa.setEmpresa(empresa);
        caixa.setUsuario(usuario);
        caixa.setSaldoInicial(saldoInicial);
        caixa.setDataAbertura(LocalDateTime.now());
        caixa.setStatus(StatusCaixa.ABERTO);

        return caixaRepository.save(caixa);
    }

    public Caixa buscarAberto(Long empresaId) {

        return caixaRepository
                .findByEmpresaIdAndStatus(
                        empresaId,
                        StatusCaixa.ABERTO
                )
                .orElse(null);
    }

    // LISTAR TODOS OS CAIXAS DA EMPRESA

    @Transactional(readOnly = true)
    public List<Caixa> listarPorEmpresa(Long empresaId) {

        return caixaRepository
                .findByEmpresaIdOrderByDataAberturaDesc(
                        empresaId
                );
    }

    // BUSCAR CAIXA PELO ID, RESPEITANDO A EMPRESA

    @Transactional(readOnly = true)
    public Caixa buscarPorIdEEmpresa(
            Long caixaId,
            Long empresaId
    ) {

        return caixaRepository
                .findById(caixaId)
                .filter(caixa ->
                        caixa.getEmpresa() != null
                                && empresaId.equals(
                                caixa.getEmpresa().getId()
                        )
                )
                .orElse(null);
    }

    @Transactional
    public Caixa fechar(Empresa empresa) {

        Caixa caixa = caixaRepository
                .findByEmpresaIdAndStatus(
                        empresa.getId(),
                        StatusCaixa.ABERTO
                )
                .orElseThrow(() ->
                        new RegraNegocioException(
                                "Não existe caixa aberto"
                        )
                );

        List<MovimentacaoCaixa> movimentacoes =
                movimentacaoRepository
                        .findByCaixaIdOrderByDataDesc(
                                caixa.getId()
                        );

        BigDecimal saldoFinal = caixa.getSaldoInicial();

        for (MovimentacaoCaixa movimentacao : movimentacoes) {

            switch (movimentacao.getTipo()) {

                case VENDA, RECEBIMENTO, ENTRADA, SUPRIMENTO ->
                        saldoFinal = saldoFinal.add(
                                movimentacao.getValor()
                        );

                case SAIDA, SANGRIA, ESTORNO_VENDA ->
                        saldoFinal = saldoFinal.subtract(
                                movimentacao.getValor()
                        );
            }
        }

        caixa.setSaldoFinal(saldoFinal);
        caixa.setDataFechamento(LocalDateTime.now());
        caixa.setStatus(StatusCaixa.FECHADO);

        return caixaRepository.save(caixa);
    }
}
