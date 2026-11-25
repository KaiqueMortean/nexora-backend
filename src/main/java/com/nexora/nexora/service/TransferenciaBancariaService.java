
package com.nexora.nexora.service;

import com.nexora.nexora.dto.TransferenciaBancariaRequest;
import com.nexora.nexora.dto.TransferenciaBancariaResponse;
import com.nexora.nexora.exception.RegraNegocioException;
import com.nexora.nexora.model.*;
import com.nexora.nexora.repository.ContaBancariaRepository;
import com.nexora.nexora.repository.MovimentacaoBancariaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class TransferenciaBancariaService {

    private final ContaBancariaRepository contaRepository;
    private final MovimentacaoBancariaRepository movimentacaoRepository;
    private final MovimentacaoBancariaService movimentacaoService;

    public TransferenciaBancariaService(
            ContaBancariaRepository contaRepository,
            MovimentacaoBancariaRepository movimentacaoRepository,
            MovimentacaoBancariaService movimentacaoService
    ) {
        this.contaRepository = contaRepository;
        this.movimentacaoRepository = movimentacaoRepository;
        this.movimentacaoService = movimentacaoService;
    }

    @Transactional
    public TransferenciaBancariaResponse transferir(
            TransferenciaBancariaRequest request,
            Usuario usuario
    ) {

        if (usuario == null || usuario.getEmpresa() == null) {
            throw new RegraNegocioException(
                    "Usuário não possui empresa vinculada"
            );
        }

        if (request == null) {
            throw new RegraNegocioException(
                    "Dados da transferência são obrigatórios"
            );
        }

        Long origemId = request.contaOrigemId();
        Long destinoId = request.contaDestinoId();
        BigDecimal valor = request.valor();

        if (origemId == null || destinoId == null) {
            throw new RegraNegocioException(
                    "As contas de origem e destino são obrigatórias"
            );
        }

        if (origemId.equals(destinoId)) {
            throw new RegraNegocioException(
                    "A conta de origem deve ser diferente da conta de destino"
            );
        }

        if (valor == null
                || valor.compareTo(BigDecimal.ZERO) <= 0
                || valor.scale() > 2
                || valor.precision() - valor.scale() > 13) {
            throw new RegraNegocioException(
                    "O valor da transferência é inválido"
            );
        }

        String chave = request.chaveIdempotencia();

        if (chave == null || chave.isBlank()
                || chave.trim().length() > 100) {
            throw new RegraNegocioException(
                    "A chave de idempotência é obrigatória"
            );
        }

        chave = chave.trim();

        Long empresaId = usuario.getEmpresa().getId();

        // Bloqueia as contas sempre em ordem crescente de ID.
        // Isso reduz o risco de deadlock entre transferências.

        Long primeiroId = Math.min(origemId, destinoId);
        Long segundoId = Math.max(origemId, destinoId);

        ContaBancaria primeira = contaRepository
                .buscarParaMovimentar(primeiroId, empresaId)
                .orElseThrow(() -> new RegraNegocioException(
                        "Conta bancária não encontrada"
                ));

        ContaBancaria segunda = contaRepository
                .buscarParaMovimentar(segundoId, empresaId)
                .orElseThrow(() -> new RegraNegocioException(
                        "Conta bancária não encontrada"
                ));

        ContaBancaria origem = origemId.equals(primeiroId)
                ? primeira : segunda;

        ContaBancaria destino = destinoId.equals(primeiroId)
                ? primeira : segunda;

        // Cada transferência utiliza duas chaves distintas.
        // A chave enviada pelo cliente é utilizada como base.

        String chaveSaida = chave + ":S";
        String chaveEntrada = chave + ":E";

        if (chaveSaida.length() > 100
                || chaveEntrada.length() > 100) {
            throw new RegraNegocioException(
                    "A chave de idempotência deve ter até 98 caracteres"
            );
        }


        var movimentacaoExistente = movimentacaoRepository
                .findByEmpresaIdAndChaveIdempotencia(
                        empresaId,
                        chaveSaida
                );

        if (movimentacaoExistente.isPresent()) {

            MovimentacaoBancaria saidaExistente =
                    movimentacaoExistente.get();

            if (saidaExistente.getTipo()
                    != TipoMovimentacaoBancaria.TRANSFERENCIA_SAIDA
                    || saidaExistente.getTransferenciaId() == null) {

                throw new RegraNegocioException(
                        "A chave de idempotência já está em uso"
                );
            }

            List<MovimentacaoBancaria> existentes =
                    movimentacaoRepository
                            .findByTransferenciaIdAndEmpresaId(
                                    saidaExistente.getTransferenciaId(),
                                    empresaId
                            );

            if (existentes.size() != 2) {
                throw new RegraNegocioException(
                        "Transferência inconsistente"
                );
            }

            return recuperarTransferencia(
                    existentes,
                    request,
                    empresaId
            );
        }



        if (movimentacaoRepository
                .findByEmpresaIdAndChaveIdempotencia(
                        empresaId, chaveSaida
                ).isPresent()
                ||
                movimentacaoRepository
                        .findByEmpresaIdAndChaveIdempotencia(
                                empresaId, chaveEntrada
                        ).isPresent()) {

            throw new RegraNegocioException(
                    "A chave de idempotência já está em uso"
            );
        }


        if (!Boolean.TRUE.equals(origem.getAtiva())
                || !Boolean.TRUE.equals(destino.getAtiva())) {
            throw new RegraNegocioException(
                    "As duas contas precisam estar ativas"
            );
        }

        BigDecimal saldoOrigem =
                movimentacaoService.calcularSaldo(
                        origemId,
                        empresaId
                );

        if (saldoOrigem.compareTo(valor) < 0) {
            throw new RegraNegocioException(
                    "Saldo insuficiente para transferência"
            );
        }

        // Registra as duas pontas na mesma transação.

        String transferenciaId = UUID.randomUUID().toString();
        LocalDateTime data = LocalDateTime.now();

        MovimentacaoBancaria saida = criarMovimentacao(
                origem,
                usuario,
                valor,
                TipoMovimentacaoBancaria.TRANSFERENCIA_SAIDA,
                request.descricao(),
                transferenciaId,
                chaveSaida,
                data
        );

        MovimentacaoBancaria entrada = criarMovimentacao(
                destino,
                usuario,
                valor,
                TipoMovimentacaoBancaria.TRANSFERENCIA_ENTRADA,
                request.descricao(),
                transferenciaId,
                chaveEntrada,
                data
        );

        movimentacaoRepository.saveAllAndFlush(
                List.of(saida, entrada)
        );

        return new TransferenciaBancariaResponse(
                transferenciaId,
                origemId,
                destinoId,
                valor,
                request.descricao(),
                data,
                saida.getId(),
                entrada.getId(),
                movimentacaoService.calcularSaldo(
                        origemId, empresaId
                ),
                movimentacaoService.calcularSaldo(
                        destinoId, empresaId
                )
        );
    }

    private MovimentacaoBancaria criarMovimentacao(
            ContaBancaria conta,
            Usuario usuario,
            BigDecimal valor,
            TipoMovimentacaoBancaria tipo,
            String descricao,
            String transferenciaId,
            String chaveIdempotencia,
            LocalDateTime data
    ) {

        MovimentacaoBancaria movimentacao =
                new MovimentacaoBancaria();

        movimentacao.setContaBancaria(conta);
        movimentacao.setEmpresa(usuario.getEmpresa());
        movimentacao.setUsuario(usuario);
        movimentacao.setValor(valor);
        movimentacao.setTipo(tipo);
        movimentacao.setDescricao(descricao);
        movimentacao.setTransferenciaId(transferenciaId);
        movimentacao.setChaveIdempotencia(chaveIdempotencia);
        movimentacao.setData(data);

        return movimentacao;
    }

    private TransferenciaBancariaResponse recuperarTransferencia(
            List<MovimentacaoBancaria> existentes,
            TransferenciaBancariaRequest request,
            Long empresaId
    ) {

        MovimentacaoBancaria saida = existentes.stream()
                .filter(m -> m.getTipo()
                        == TipoMovimentacaoBancaria.TRANSFERENCIA_SAIDA)
                .findFirst()
                .orElseThrow(() -> new RegraNegocioException(
                        "Transferência inconsistente: saída não encontrada"
                ));

        MovimentacaoBancaria entrada = existentes.stream()
                .filter(m -> m.getTipo()
                        == TipoMovimentacaoBancaria.TRANSFERENCIA_ENTRADA)
                .findFirst()
                .orElseThrow(() -> new RegraNegocioException(
                        "Transferência inconsistente: entrada não encontrada"
                ));

        boolean mesmosDados =
                saida.getContaBancaria().getId()
                        .equals(request.contaOrigemId())
                        && entrada.getContaBancaria().getId()
                        .equals(request.contaDestinoId())
                        && saida.getValor().compareTo(request.valor()) == 0
                        && entrada.getValor().compareTo(request.valor()) == 0
                        && Objects.equals(
                        saida.getDescricao(),
                        request.descricao()
                )
                        && Objects.equals(
                        entrada.getDescricao(),
                        request.descricao()
                );

        if (!mesmosDados) {
            throw new RegraNegocioException(
                    "Esta chave já foi utilizada em outra transferência"
            );
        }

        return new TransferenciaBancariaResponse(
                saida.getTransferenciaId(),
                request.contaOrigemId(),
                request.contaDestinoId(),
                request.valor(),
                request.descricao(),
                saida.getData(),
                saida.getId(),
                entrada.getId(),
                movimentacaoService.calcularSaldo(
                        request.contaOrigemId(), empresaId
                ),
                movimentacaoService.calcularSaldo(
                        request.contaDestinoId(), empresaId
                )
        );
    }
}
