
package com.nexora.nexora.service;

import com.nexora.nexora.dto.MovimentacaoBancariaRequest;
import com.nexora.nexora.dto.MovimentacaoBancariaResponse;
import com.nexora.nexora.exception.RegraNegocioException;
import com.nexora.nexora.model.*;
import com.nexora.nexora.repository.ContaBancariaRepository;
import com.nexora.nexora.repository.MovimentacaoBancariaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class MovimentacaoBancariaService {

    private final MovimentacaoBancariaRepository movimentacaoRepository;
    private final ContaBancariaRepository contaRepository;

    public MovimentacaoBancariaService(
            MovimentacaoBancariaRepository movimentacaoRepository,
            ContaBancariaRepository contaRepository
    ) {
        this.movimentacaoRepository = movimentacaoRepository;
        this.contaRepository = contaRepository;
    }

    @Transactional
    public MovimentacaoBancariaResponse registrar(
            MovimentacaoBancariaRequest request,
            Usuario usuario
    ) {

        if (usuario == null || usuario.getEmpresa() == null) {
            throw new RegraNegocioException(
                    "Usuário não possui empresa vinculada"
            );
        }

        if (request == null) {
            throw new RegraNegocioException(
                    "Dados da movimentação são obrigatórios"
            );
        }

        if (request.contaBancariaId() == null) {
            throw new RegraNegocioException(
                    "Conta bancária é obrigatória"
            );
        }

        Long empresaId = usuario.getEmpresa().getId();

        TipoMovimentacaoBancaria tipo = request.tipo();

        if (tipo != TipoMovimentacaoBancaria.ENTRADA
                && tipo != TipoMovimentacaoBancaria.SAIDA) {
            throw new RegraNegocioException(
                    "Utilize o módulo de transferências para esse tipo"
            );
        }

        BigDecimal valor = request.valor();

        if (valor == null
                || valor.compareTo(BigDecimal.ZERO) <= 0
                || valor.scale() > 2
                || valor.precision() - valor.scale() > 13) {
            throw new RegraNegocioException(
                    "O valor deve ser positivo e possuir até duas casas decimais"
            );
        }

        String chave = request.chaveIdempotencia();

        if (chave == null || chave.isBlank()
                || chave.length() > 100) {
            throw new RegraNegocioException(
                    "A chave de idempotência é obrigatória e deve ter até 100 caracteres"
            );
        }

        chave = chave.trim();

        // Bloqueia a conta durante toda a operação.
        ContaBancaria conta = contaRepository
                .buscarParaMovimentar(
                        request.contaBancariaId(),
                        empresaId
                )
                .orElseThrow(() -> new RegraNegocioException(
                        "Conta bancária não encontrada"
                ));

        // Procura uma operação anterior com a mesma chave.
        Optional<MovimentacaoBancaria> existente =
                movimentacaoRepository
                        .findByEmpresaIdAndChaveIdempotencia(
                                empresaId,
                                chave
                        );

        if (existente.isPresent()) {

            MovimentacaoBancaria anterior = existente.get();

            boolean mesmaConta =
                    anterior.getContaBancaria().getId()
                            .equals(conta.getId());

            boolean mesmoTipo =
                    anterior.getTipo() == tipo;

            boolean mesmoValor =
                    anterior.getValor().compareTo(valor) == 0;

            boolean mesmaDescricao =
                    java.util.Objects.equals(
                            anterior.getDescricao(),
                            request.descricao()
                    );

            if (!mesmaConta || !mesmoTipo
                    || !mesmoValor || !mesmaDescricao) {
                throw new RegraNegocioException(
                        "Esta chave de idempotência já foi utilizada em outra operação"
                );
            }

            // Reenvio legítimo: devolve o registro original.
            return converter(anterior);
        }

        if (!Boolean.TRUE.equals(conta.getAtiva())) {
            throw new RegraNegocioException(
                    "A conta bancária está inativa"
            );
        }

        if (tipo == TipoMovimentacaoBancaria.SAIDA) {

            BigDecimal saldoAtual = calcularSaldo(
                    conta.getId(),
                    empresaId
            );

            if (saldoAtual.compareTo(valor) < 0) {
                throw new RegraNegocioException(
                        "Saldo bancário insuficiente. Disponível: R$ "
                                + saldoAtual
                );
            }
        }

        MovimentacaoBancaria movimentacao =
                new MovimentacaoBancaria();

        movimentacao.setData(LocalDateTime.now());
        movimentacao.setValor(valor);
        movimentacao.setTipo(tipo);
        movimentacao.setDescricao(request.descricao());
        movimentacao.setContaBancaria(conta);
        movimentacao.setEmpresa(usuario.getEmpresa());
        movimentacao.setUsuario(usuario);
        movimentacao.setChaveIdempotencia(chave);

        return converter(
                movimentacaoRepository.save(movimentacao)
        );
    }

    @Transactional(readOnly = true)
    public List<MovimentacaoBancariaResponse> listar(
            Long contaId,
            Long empresaId
    ) {

        contaRepository.findByIdAndEmpresaId(contaId, empresaId)
                .orElseThrow(() -> new RegraNegocioException(
                        "Conta bancária não encontrada"
                ));

        return movimentacaoRepository
                .findByContaBancariaIdAndEmpresaIdOrderByDataDescIdDesc(
                        contaId,
                        empresaId
                )
                .stream()
                .map(this::converter)
                .toList();
    }

    @Transactional(readOnly = true)
    public BigDecimal calcularSaldo(
            Long contaId,
            Long empresaId
    ) {

        ContaBancaria conta = contaRepository
                .findByIdAndEmpresaId(contaId, empresaId)
                .orElseThrow(() -> new RegraNegocioException(
                        "Conta bancária não encontrada"
                ));

        BigDecimal entradas = movimentacaoRepository.somarPorTipo(
                contaId,
                empresaId,
                TipoMovimentacaoBancaria.ENTRADA
        );

        BigDecimal saidas = movimentacaoRepository.somarPorTipo(
                contaId,
                empresaId,
                TipoMovimentacaoBancaria.SAIDA
        );

        BigDecimal transferenciasEntrada =
                movimentacaoRepository.somarPorTipo(
                        contaId,
                        empresaId,
                        TipoMovimentacaoBancaria.TRANSFERENCIA_ENTRADA
                );

        BigDecimal transferenciasSaida =
                movimentacaoRepository.somarPorTipo(
                        contaId,
                        empresaId,
                        TipoMovimentacaoBancaria.TRANSFERENCIA_SAIDA
                );

        return conta.getSaldoInicial()
                .add(entradas)
                .add(transferenciasEntrada)
                .subtract(saidas)
                .subtract(transferenciasSaida);
    }

    private MovimentacaoBancariaResponse converter(
            MovimentacaoBancaria movimentacao
    ) {

        return new MovimentacaoBancariaResponse(
                movimentacao.getId(),
                movimentacao.getData(),
                movimentacao.getTipo(),
                movimentacao.getDescricao(),
                movimentacao.getValor(),
                movimentacao.getContaBancaria().getId(),
                movimentacao.getEmpresa().getId(),
                movimentacao.getUsuario().getId(),
                movimentacao.getTransferenciaId()
        );
    }
}
