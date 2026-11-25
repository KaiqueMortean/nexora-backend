
package com.nexora.nexora.service;

import com.nexora.nexora.exception.RegraNegocioException;
import com.nexora.nexora.model.*;
import com.nexora.nexora.repository.CaixaRepository;
import com.nexora.nexora.repository.MovimentacaoCaixaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MovimentacaoCaixaService {

    private final MovimentacaoCaixaRepository movimentacaoRepository;
    private final CaixaRepository caixaRepository;

    public MovimentacaoCaixaService(
            MovimentacaoCaixaRepository movimentacaoRepository,
            CaixaRepository caixaRepository
    ) {
        this.movimentacaoRepository = movimentacaoRepository;
        this.caixaRepository = caixaRepository;
    }

    @Transactional
    public MovimentacaoCaixa registrar(
            BigDecimal valor,
            TipoMovimentacaoCaixa tipo,
            String descricao,
            Empresa empresa,
            Usuario usuario
    ) {

        if (empresa == null || usuario == null
                || usuario.getEmpresa() == null
                || !empresa.getId().equals(usuario.getEmpresa().getId())) {

            throw new RegraNegocioException(
                    "Usuário não pertence à empresa informada"
            );
        }

        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RegraNegocioException(
                    "O valor deve ser maior que zero"
            );
        }

        if (tipo == null) {
            throw new RegraNegocioException(
                    "O tipo de movimentação é obrigatório"
            );
        }

        // Somente movimentações manuais são permitidas.
        // Vendas, recebimentos e estornos são registrados
        // automaticamente pelos serviços responsáveis.

        switch (tipo) {

            case ENTRADA, SAIDA, SANGRIA, SUPRIMENTO -> {
                // Movimentação manual permitida.
            }

            case VENDA, RECEBIMENTO, ESTORNO_VENDA ->
                    throw new RegraNegocioException(
                            "Este tipo de movimentação só pode ser registrado automaticamente"
                    );
        }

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

        MovimentacaoCaixa movimentacao = new MovimentacaoCaixa();

        movimentacao.setCaixa(caixa);
        movimentacao.setEmpresa(empresa);
        movimentacao.setUsuario(usuario);
        movimentacao.setValor(valor);
        movimentacao.setTipo(tipo);
        movimentacao.setDescricao(descricao);
        movimentacao.setData(LocalDateTime.now());

        return movimentacaoRepository.save(movimentacao);
    }

    public List<MovimentacaoCaixa> listar(Long caixaId) {

        return movimentacaoRepository
                .findByCaixaIdOrderByDataDesc(caixaId);
    }

    public BigDecimal calcularSaldo(Caixa caixa) {

        List<MovimentacaoCaixa> movimentacoes =
                movimentacaoRepository.findByCaixaIdOrderByDataDesc(
                        caixa.getId()
                );

        BigDecimal saldo = caixa.getSaldoInicial();

        for (MovimentacaoCaixa movimentacao : movimentacoes) {

            switch (movimentacao.getTipo()) {

                case VENDA, RECEBIMENTO, ENTRADA, SUPRIMENTO ->
                        saldo = saldo.add(movimentacao.getValor());

                case SAIDA, SANGRIA, ESTORNO_VENDA ->
                        saldo = saldo.subtract(movimentacao.getValor());
            }
        }

        return saldo;
    }
}
