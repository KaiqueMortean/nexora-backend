

package com.nexora.nexora.service;

import com.nexora.nexora.dto.ContaPagarRequest;
import com.nexora.nexora.dto.ContaPagarResponse;
import com.nexora.nexora.exception.RegraNegocioException;

import com.nexora.nexora.model.Caixa;
import com.nexora.nexora.model.ContaPagar;
import com.nexora.nexora.model.MovimentacaoCaixa;
import com.nexora.nexora.model.StatusCaixa;
import com.nexora.nexora.model.StatusContaPagar;
import com.nexora.nexora.model.TipoMovimentacaoCaixa;
import com.nexora.nexora.model.Usuario;

import com.nexora.nexora.repository.CaixaRepository;
import com.nexora.nexora.repository.ContaPagarRepository;
import com.nexora.nexora.repository.MovimentacaoCaixaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import com.nexora.nexora.dto.ResumoContasPagarResponse;

@Service
public class ContaPagarService {

    private final ContaPagarRepository contaPagarRepository;
    private final CaixaRepository caixaRepository;
    private final MovimentacaoCaixaRepository movimentacaoRepository;

    public ContaPagarService(
            ContaPagarRepository contaPagarRepository,
            CaixaRepository caixaRepository,
            MovimentacaoCaixaRepository movimentacaoRepository
    ) {
        this.contaPagarRepository = contaPagarRepository;
        this.caixaRepository = caixaRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }

    // ==========================================
    // CADASTRAR CONTA A PAGAR
    // ==========================================

    @Transactional
    public ContaPagarResponse cadastrar(
            ContaPagarRequest request,
            Usuario usuario
    ) {

        if (usuario == null || usuario.getEmpresa() == null) {
            throw new RegraNegocioException(
                    "Usuário não possui empresa vinculada"
            );
        }

        if (request == null) {
            throw new RegraNegocioException(
                    "Os dados da conta são obrigatórios"
            );
        }

        if (request.descricao() == null ||
                request.descricao().isBlank()) {

            throw new RegraNegocioException(
                    "A descrição é obrigatória"
            );
        }

        if (request.descricao().length() > 255) {
            throw new RegraNegocioException(
                    "A descrição deve ter no máximo 255 caracteres"
            );
        }

        if (request.valor() == null ||
                request.valor().compareTo(BigDecimal.ZERO) <= 0) {

            throw new RegraNegocioException(
                    "O valor deve ser maior que zero"
            );
        }

        if (request.valor().scale() > 2 ||
                request.valor().precision() -
                        request.valor().scale() > 13) {

            throw new RegraNegocioException(
                    "Valor inválido: utilize no máximo 13 dígitos inteiros e 2 decimais"
            );
        }

        if (request.dataVencimento() == null) {
            throw new RegraNegocioException(
                    "A data de vencimento é obrigatória"
            );
        }

        ContaPagar conta = new ContaPagar();

        conta.setDescricao(request.descricao().trim());
        conta.setValor(request.valor());
        conta.setDataVencimento(request.dataVencimento());

        conta.setDataCadastro(LocalDateTime.now());
        conta.setDataPagamento(null);

        conta.setCategoria(request.categoria());
        conta.setFornecedor(request.fornecedor());

        conta.setEmpresa(usuario.getEmpresa());
        conta.setUsuario(usuario);

        if (request.dataVencimento().isBefore(LocalDate.now())) {
            conta.setStatus(StatusContaPagar.VENCIDO);
        } else {
            conta.setStatus(StatusContaPagar.PENDENTE);
        }

        ContaPagar contaSalva = contaPagarRepository.save(conta);

        return toResponse(contaSalva);
    }

    // ==========================================
    // LISTAR CONTAS DA EMPRESA
    // ==========================================

    @Transactional(readOnly = true)
    public List<ContaPagarResponse> listarPorEmpresa(
            Long empresaId
    ) {

        if (empresaId == null) {
            throw new RegraNegocioException(
                    "Empresa é obrigatória"
            );
        }

        return contaPagarRepository
                .findByEmpresaIdOrderByDataVencimentoAsc(empresaId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ==========================================
    // BUSCAR CONTA POR ID
    // ==========================================

    @Transactional(readOnly = true)
    public ContaPagarResponse buscarPorId(
            Long id,
            Long empresaId
    ) {

        if (id == null || empresaId == null) {
            throw new RegraNegocioException(
                    "Conta e empresa são obrigatórias"
            );
        }

        ContaPagar conta = contaPagarRepository
                .findByIdAndEmpresaId(id, empresaId)
                .orElseThrow(() -> new RegraNegocioException(
                        "Conta a pagar não encontrada"
                ));

        return toResponse(conta);
    }

    // ==========================================
    // PAGAR CONTA
    // ==========================================

    @Transactional
    public ContaPagarResponse pagar(
            Long contaId,
            Long empresaId,
            Usuario usuario
    ) {

        if (usuario == null
                || usuario.getEmpresa() == null
                || empresaId == null
                || !empresaId.equals(usuario.getEmpresa().getId())) {

            throw new RegraNegocioException(
                    "Usuário não pertence à empresa informada"
            );
        }

        if (contaId == null) {
            throw new RegraNegocioException(
                    "O ID da conta é obrigatório"
            );
        }

        // BLOQUEAR A CONTA DURANTE O PAGAMENTO

        ContaPagar conta = contaPagarRepository
                .findComLockByIdAndEmpresaId(
                        contaId,
                        empresaId
                )
                .orElseThrow(() -> new RegraNegocioException(
                        "Conta a pagar não encontrada"
                ));

        // IMPEDIR PAGAMENTO DUPLICADO

        if (conta.getStatus() == StatusContaPagar.PAGO) {
            throw new RegraNegocioException(
                    "Esta conta já foi paga"
            );
        }

        if (conta.getStatus() == StatusContaPagar.CANCELADO) {
            throw new RegraNegocioException(
                    "Não é possível pagar uma conta cancelada"
            );
        }

        // VERIFICAR SE EXISTE CAIXA ABERTO

        Caixa caixa = caixaRepository
                .findByEmpresaIdAndStatus(
                        empresaId,
                        StatusCaixa.ABERTO
                )
                .orElseThrow(() -> new RegraNegocioException(
                        "Não existe caixa aberto"
                ));

        // REGISTRAR SAÍDA DO DINHEIRO

        LocalDateTime dataPagamento = LocalDateTime.now();

        MovimentacaoCaixa movimentacao = new MovimentacaoCaixa();

        movimentacao.setCaixa(caixa);
        movimentacao.setEmpresa(usuario.getEmpresa());
        movimentacao.setUsuario(usuario);

        movimentacao.setValor(conta.getValor());
        movimentacao.setTipo(TipoMovimentacaoCaixa.SAIDA);

        movimentacao.setDescricao(
                "Pagamento da conta #" + conta.getId()
                        + " - " + conta.getDescricao()
        );

        movimentacao.setData(dataPagamento);

        movimentacaoRepository.save(movimentacao);

        // ATUALIZAR CONTA COMO PAGA

        conta.setStatus(StatusContaPagar.PAGO);
        conta.setDataPagamento(dataPagamento);

        ContaPagar contaPaga = contaPagarRepository.save(conta);

        return toResponse(contaPaga);
    }

    // ==========================================
    // CONVERTER ENTIDADE PARA RESPONSE
    // ==========================================

    private ContaPagarResponse toResponse(ContaPagar conta) {

        StatusContaPagar statusAtual = conta.getStatus();

        // IDENTIFICAR CONTAS VENCIDAS

        if (statusAtual == StatusContaPagar.PENDENTE
                && conta.getDataVencimento().isBefore(LocalDate.now())) {

            statusAtual = StatusContaPagar.VENCIDO;
        }

        return new ContaPagarResponse(
                conta.getId(),
                conta.getDescricao(),
                conta.getValor(),
                conta.getDataVencimento(),
                conta.getDataCadastro(),
                conta.getDataPagamento(),
                statusAtual,
                conta.getCategoria(),
                conta.getFornecedor(),
                conta.getEmpresa().getId(),
                conta.getUsuario().getId()
        );
    }


    @Transactional
    public ContaPagarResponse cancelar(
            Long contaId,
            Long empresaId,
            Usuario usuario
    ) {

        if (usuario == null
                || usuario.getEmpresa() == null
                || empresaId == null
                || !empresaId.equals(usuario.getEmpresa().getId())) {

            throw new RegraNegocioException(
                    "Usuário não pertence à empresa informada"
            );
        }

        if (contaId == null) {
            throw new RegraNegocioException(
                    "O ID da conta é obrigatório"
            );
        }

        // BLOQUEAR A CONTA DURANTE O CANCELAMENTO

        ContaPagar conta = contaPagarRepository
                .findComLockByIdAndEmpresaId(contaId, empresaId)
                .orElseThrow(() -> new RegraNegocioException(
                        "Conta a pagar não encontrada"
                ));

        // VALIDAR STATUS

        if (conta.getStatus() == StatusContaPagar.PAGO) {
            throw new RegraNegocioException(
                    "Não é possível cancelar uma conta já paga"
            );
        }

        if (conta.getStatus() == StatusContaPagar.CANCELADO) {
            throw new RegraNegocioException(
                    "Esta conta já foi cancelada"
            );
        }

        // CANCELAR SEM EXCLUIR DO HISTÓRICO

        conta.setStatus(StatusContaPagar.CANCELADO);

        ContaPagar contaCancelada =
                contaPagarRepository.save(conta);

        return toResponse(contaCancelada);
    }


    @Transactional(readOnly = true)
    public List<ContaPagarResponse> listarPorStatus(
            Long empresaId,
            StatusContaPagar status
    ) {

        if (empresaId == null) {
            throw new RegraNegocioException(
                    "Empresa é obrigatória"
            );
        }

        if (status == null) {
            throw new RegraNegocioException(
                    "O status é obrigatório"
            );
        }

        // Busca as contas da empresa e calcula
        // o status atualizado de cada uma.

        return contaPagarRepository
                .findByEmpresaIdOrderByDataVencimentoAsc(empresaId)
                .stream()
                .map(this::toResponse)
                .filter(conta -> conta.status() == status)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResumoContasPagarResponse obterResumo(Long empresaId) {

        if (empresaId == null) {
            throw new RegraNegocioException(
                    "Empresa é obrigatória"
            );
        }

        List<ContaPagarResponse> contas =
                contaPagarRepository
                        .findByEmpresaIdOrderByDataVencimentoAsc(empresaId)
                        .stream()
                        .map(this::toResponse)
                        .toList();

        BigDecimal totalPendente = BigDecimal.ZERO;
        BigDecimal totalVencido = BigDecimal.ZERO;
        BigDecimal totalPago = BigDecimal.ZERO;
        BigDecimal totalCancelado = BigDecimal.ZERO;

        long quantidadePendente = 0;
        long quantidadeVencida = 0;
        long quantidadePaga = 0;
        long quantidadeCancelada = 0;

        for (ContaPagarResponse conta : contas) {

            switch (conta.status()) {

                case PENDENTE -> {
                    totalPendente = totalPendente.add(conta.valor());
                    quantidadePendente++;
                }

                case VENCIDO -> {
                    totalVencido = totalVencido.add(conta.valor());
                    quantidadeVencida++;
                }

                case PAGO -> {
                    totalPago = totalPago.add(conta.valor());
                    quantidadePaga++;
                }

                case CANCELADO -> {
                    totalCancelado = totalCancelado.add(conta.valor());
                    quantidadeCancelada++;
                }
            }
        }

        BigDecimal totalEmAberto =
                totalPendente.add(totalVencido);

        return new ResumoContasPagarResponse(
                totalPendente,
                totalVencido,
                totalPago,
                totalCancelado,
                totalEmAberto,
                quantidadePendente,
                quantidadeVencida,
                quantidadePaga,
                quantidadeCancelada
        );
    }


}
