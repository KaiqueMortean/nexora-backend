
package com.nexora.nexora.service;

import com.nexora.nexora.dto.ClienteDividaResponse;
import com.nexora.nexora.dto.ResumoFinanceiroResponse;
import com.nexora.nexora.exception.RegraNegocioException;
import com.nexora.nexora.exception.RecursoNaoEncontradoException;
import com.nexora.nexora.model.*;
import com.nexora.nexora.repository.CaixaRepository;
import com.nexora.nexora.repository.ContaReceberRepository;
import com.nexora.nexora.repository.MovimentacaoCaixaRepository;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ContaReceberService {

    private final ContaReceberRepository repository;
    private final CaixaRepository caixaRepository;
    private final MovimentacaoCaixaRepository movimentacaoCaixaRepository;

    public ContaReceberService(
            ContaReceberRepository repository,
            CaixaRepository caixaRepository,
            MovimentacaoCaixaRepository movimentacaoCaixaRepository
    ) {
        this.repository = repository;
        this.caixaRepository = caixaRepository;
        this.movimentacaoCaixaRepository = movimentacaoCaixaRepository;
    }

    public List<ContaReceber> listarPorEmpresa(Long empresaId) {

        List<ContaReceber> contas = repository.findByEmpresaId(empresaId);

        for (ContaReceber conta : contas) {
            atualizarStatusVencido(conta);
        }

        return contas;
    }

    public ContaReceber buscarPorIdEEmpresa(
            Long id,
            Long empresaId
    ) {

        ContaReceber conta = repository
                .findByIdAndEmpresaId(id, empresaId)
                .orElse(null);

        if (conta != null) {
            atualizarStatusVencido(conta);
        }

        return conta;
    }

    @Transactional
    public ContaReceber pagar(
            Long id,
            Long empresaId,
            Usuario usuario
    ) {

        ContaReceber conta = repository
                .findComLockByIdAndEmpresaId(id, empresaId)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "Conta a receber não encontrada"
                        )
                );

        if (usuario == null
                || usuario.getEmpresa() == null
                || !empresaId.equals(usuario.getEmpresa().getId())) {
            throw new RegraNegocioException(
                    "Usuário não pertence à empresa desta conta"
            );
        }

        if (conta.getStatus() == StatusContaReceber.PAGO) {
            throw new RegraNegocioException(
                    "Esta conta já foi paga"
            );
        }

        if (conta.getStatus() == StatusContaReceber.CANCELADO) {
            throw new RegraNegocioException(
                    "Não é possível receber uma conta cancelada"
            );
        }

        if (conta.getStatus() != StatusContaReceber.PENDENTE
                && conta.getStatus() != StatusContaReceber.VENCIDO) {
            throw new RegraNegocioException(
                    "Esta conta não está disponível para pagamento"
            );
        }

        Caixa caixa = caixaRepository
                .findByEmpresaIdAndStatus(
                        empresaId,
                        StatusCaixa.ABERTO
                )
                .orElseThrow(() ->
                        new RegraNegocioException(
                                "É necessário abrir o caixa para receber uma conta"
                        )
                );

        LocalDateTime agora = LocalDateTime.now();

        conta.setStatus(StatusContaReceber.PAGO);
        conta.setDataPagamento(agora);

        ContaReceber contaPaga = repository.save(conta);

        MovimentacaoCaixa movimentacao = new MovimentacaoCaixa();

        movimentacao.setCaixa(caixa);
        movimentacao.setEmpresa(contaPaga.getEmpresa());
        movimentacao.setUsuario(usuario);
        movimentacao.setValor(contaPaga.getValor());
        movimentacao.setTipo(TipoMovimentacaoCaixa.RECEBIMENTO);
        movimentacao.setDescricao(
                "Recebimento da conta #" + contaPaga.getId()
        );
        movimentacao.setData(agora);

        movimentacaoCaixaRepository.save(movimentacao);

        return contaPaga;
    }

    private void atualizarStatusVencido(ContaReceber conta) {

        if (conta.getStatus() == StatusContaReceber.PENDENTE
                && conta.getVencimento() != null
                && conta.getVencimento().isBefore(LocalDate.now())) {

            conta.setStatus(StatusContaReceber.VENCIDO);
            repository.save(conta);
        }
    }

    public ResumoFinanceiroResponse gerarResumo(Long empresaId) {

        List<ContaReceber> contas = listarPorEmpresa(empresaId);

        BigDecimal pendente = BigDecimal.ZERO;
        BigDecimal vencido = BigDecimal.ZERO;
        BigDecimal recebido = BigDecimal.ZERO;

        for (ContaReceber conta : contas) {

            if (conta.getStatus() == StatusContaReceber.PENDENTE) {
                pendente = pendente.add(conta.getValor());
            }

            if (conta.getStatus() == StatusContaReceber.VENCIDO) {
                vencido = vencido.add(conta.getValor());
            }

            if (conta.getStatus() == StatusContaReceber.PAGO) {
                recebido = recebido.add(conta.getValor());
            }
        }

        return new ResumoFinanceiroResponse(
                pendente,
                vencido,
                recebido
        );
    }

    public List<ContaReceber> listarPorStatus(
            Long empresaId,
            StatusContaReceber status
    ) {

        listarPorEmpresa(empresaId);

        return repository.findByEmpresaIdAndStatus(
                empresaId,
                status
        );
    }

    public ClienteDividaResponse calcularDividaCliente(
            Long empresaId,
            Long clienteId
    ) {

        List<ContaReceber> contas = listarPorEmpresa(empresaId);

        BigDecimal total = BigDecimal.ZERO;
        String nomeCliente = null;

        for (ContaReceber conta : contas) {

            if (conta.getCliente().getId().equals(clienteId)) {

                nomeCliente = conta.getCliente().getNome();

                if (conta.getStatus() == StatusContaReceber.PENDENTE
                        || conta.getStatus() == StatusContaReceber.VENCIDO) {

                    total = total.add(conta.getValor());
                }
            }
        }

        if (nomeCliente == null) {
            return null;
        }

        return new ClienteDividaResponse(
                clienteId,
                nomeCliente,
                total
        );
    }
}
