
package com.nexora.nexora.service;

import com.nexora.nexora.dto.ItemVendaRequest;
import com.nexora.nexora.dto.MovimentacaoBancariaRequest;
import com.nexora.nexora.dto.VendaRequest;
import com.nexora.nexora.exception.RegraNegocioException;
import com.nexora.nexora.exception.RecursoNaoEncontradoException;
import com.nexora.nexora.model.*;
import com.nexora.nexora.repository.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class VendaService {

    private final VendaRepository vendaRepository;
    private final ProdutoRepository produtoRepository;
    private final ClienteRepository clienteRepository;
    private final ContaReceberRepository contaReceberRepository;
    private final CaixaRepository caixaRepository;
    private final MovimentacaoCaixaRepository movimentacaoCaixaRepository;
    private final ContaBancariaRepository contaBancariaRepository;
    private final MovimentacaoBancariaService movimentacaoBancariaService;
    private final EntityManager entityManager;

    public VendaService(
            VendaRepository vendaRepository,
            ProdutoRepository produtoRepository,
            ClienteRepository clienteRepository,
            ContaReceberRepository contaReceberRepository,
            CaixaRepository caixaRepository,
            MovimentacaoCaixaRepository movimentacaoCaixaRepository,
            ContaBancariaRepository contaBancariaRepository,
            MovimentacaoBancariaService movimentacaoBancariaService,
            EntityManager entityManager
    ) {
        this.vendaRepository = vendaRepository;
        this.produtoRepository = produtoRepository;
        this.clienteRepository = clienteRepository;
        this.contaReceberRepository = contaReceberRepository;
        this.caixaRepository = caixaRepository;
        this.movimentacaoCaixaRepository = movimentacaoCaixaRepository;
        this.contaBancariaRepository = contaBancariaRepository;
        this.movimentacaoBancariaService = movimentacaoBancariaService;
        this.entityManager = entityManager;
    }

    @Transactional
    public Venda criar(
            VendaRequest request,
            Empresa empresa,
            Usuario usuario
    ) {

        if (request == null) {
            throw new RegraNegocioException(
                    "Os dados da venda são obrigatórios"
            );
        }

        if (empresa == null || empresa.getId() == null
                || usuario == null || usuario.getEmpresa() == null
                || !Objects.equals(
                empresa.getId(),
                usuario.getEmpresa().getId()
        )) {
            throw new RegraNegocioException(
                    "Empresa ou usuário inválido"
            );
        }

        FormaPagamento formaPagamento = request.getFormaPagamento();

        if (formaPagamento == null) {
            throw new RegraNegocioException(
                    "A forma de pagamento é obrigatória"
            );
        }

        String chave = request.getChaveIdempotencia();

        if (chave == null || chave.isBlank()) {
            throw new RegraNegocioException(
                    "A chave de idempotência é obrigatória"
            );
        }

        chave = chave.trim();

        if (chave.length() > 100) {
            throw new RegraNegocioException(
                    "A chave de idempotência deve ter até 100 caracteres"
            );
        }

        if (request.getItens() == null
                || request.getItens().isEmpty()) {
            throw new RegraNegocioException(
                    "A venda deve possuir pelo menos um item"
            );
        }

        // Valida os itens antes de consultar uma venda anterior.
        Map<Long, Integer> itensSolicitados = new HashMap<>();

        for (ItemVendaRequest item : request.getItens()) {

            if (item == null
                    || item.getProdutoId() == null
                    || item.getQuantidade() <= 0) {
                throw new RegraNegocioException(
                        "Produto ou quantidade inválida"
                );
            }

            itensSolicitados.merge(
                    item.getProdutoId(),
                    item.getQuantidade(),
                    Math::addExact
            );
        }

        /*
         * Bloqueia a empresa durante a criação.
         *
         * Duas requisições da mesma empresa com a mesma
         * chave serão processadas em sequência.
         *
         * Todas as criações que utilizarem este método
         * respeitarão o mesmo bloqueio.
         */
        Empresa empresaBloqueada = entityManager.find(
                Empresa.class,
                empresa.getId(),
                LockModeType.PESSIMISTIC_WRITE
        );

        if (empresaBloqueada == null) {
            throw new RegraNegocioException(
                    "Empresa não encontrada"
            );
        }

        // Verifica se a tentativa já foi processada.
        Venda existente = vendaRepository
                .findByEmpresaIdAndChaveIdempotencia(
                        empresa.getId(),
                        chave
                )
                .orElse(null);

        if (existente != null) {

            validarReenvio(
                    existente,
                    request,
                    itensSolicitados,
                    empresa.getId()
            );

            return existente;
        }

        if (formaPagamento == FormaPagamento.CARTAO_DEBITO
                || formaPagamento == FormaPagamento.CARTAO_CREDITO) {
            throw new RegraNegocioException(
                    "Pagamentos com cartão ainda não estão disponíveis"
            );
        }

        Caixa caixa = null;
        ContaBancaria contaBancaria = null;

        // DINHEIRO: exige caixa físico aberto.
        if (formaPagamento == FormaPagamento.DINHEIRO) {

            caixa = caixaRepository
                    .findByEmpresaIdAndStatus(
                            empresa.getId(),
                            StatusCaixa.ABERTO
                    )
                    .orElseThrow(() ->
                            new RegraNegocioException(
                                    "É necessário abrir o caixa para receber em dinheiro"
                            )
                    );
        }

        // PIX: exige uma conta bancária da empresa.
        if (formaPagamento == FormaPagamento.PIX) {

            if (request.getContaBancariaId() == null) {
                throw new RegraNegocioException(
                        "Selecione a conta bancária para receber o PIX"
                );
            }

            contaBancaria = contaBancariaRepository
                    .findByIdAndEmpresaId(
                            request.getContaBancariaId(),
                            empresa.getId()
                    )
                    .orElseThrow(() ->
                            new RegraNegocioException(
                                    "Conta bancária não encontrada"
                            )
                    );

            if (!Boolean.TRUE.equals(contaBancaria.getAtiva())) {
                throw new RegraNegocioException(
                        "A conta bancária está inativa"
                );
            }
        }

        // FIADO: exige cliente e vencimento.
        if (formaPagamento == FormaPagamento.FIADO) {

            if (request.getClienteId() == null) {
                throw new RegraNegocioException(
                        "Venda fiada precisa possuir um cliente"
                );
            }

            if (request.getVencimento() == null) {
                throw new RegraNegocioException(
                        "Venda fiada precisa possuir uma data de vencimento"
                );
            }

            if (request.getVencimento().isBefore(LocalDate.now())) {
                throw new RegraNegocioException(
                        "A data de vencimento não pode estar no passado"
                );
            }
        }

        Venda venda = new Venda();

        venda.setEmpresa(empresaBloqueada);
        venda.setData(LocalDateTime.now());
        venda.setFormaPagamento(formaPagamento);
        venda.setStatus(StatusVenda.ATIVA);
        venda.setTotal(BigDecimal.ZERO);
        venda.setItens(new ArrayList<>());
        venda.setContaBancaria(contaBancaria);
        venda.setChaveIdempotencia(chave);

        if (request.getClienteId() != null) {

            Cliente cliente = clienteRepository
                    .findByIdAndEmpresaIdAndAtivoTrue(
                            request.getClienteId(),
                            empresa.getId()
                    )
                    .orElseThrow(() ->
                            new RecursoNaoEncontradoException(
                                    "Cliente não encontrado ou inativo"
                            )
                    );

            venda.setCliente(cliente);
        }

        BigDecimal total = BigDecimal.ZERO;

        // Registra os itens e desconta o estoque.
        for (Map.Entry<Long, Integer> entrada :
                itensSolicitados.entrySet()) {

            Long produtoId = entrada.getKey();
            Integer quantidade = entrada.getValue();

            Produto produto = produtoRepository
                    .findComLockByIdAndEmpresaIdAndAtivoTrue(
                            produtoId,
                            empresa.getId()
                    )
                    .orElseThrow(() ->
                            new RecursoNaoEncontradoException(
                                    "Produto não encontrado ou inativo"
                            )
                    );

            if (produto.getEstoque() < quantidade) {
                throw new RegraNegocioException(
                        "Estoque insuficiente para o produto: "
                                + produto.getNome()
                );
            }

            BigDecimal precoUnitario = produto.getPreco();

            BigDecimal subtotal = precoUnitario.multiply(
                    BigDecimal.valueOf(quantidade)
            );

            ItemVenda item = new ItemVenda();

            item.setVenda(venda);
            item.setProduto(produto);
            item.setNomeProduto(produto.getNome());
            item.setQuantidade(quantidade);
            item.setPrecoUnitario(precoUnitario);
            item.setSubtotal(subtotal);

            venda.getItens().add(item);

            total = total.add(subtotal);

            produto.setEstoque(
                    produto.getEstoque() - quantidade
            );
        }

        if (total.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RegraNegocioException(
                    "O total da venda deve ser maior que zero"
            );
        }

        venda.setTotal(total);

        Venda vendaSalva = vendaRepository.save(venda);

        // DINHEIRO: registra entrada no caixa físico.
        if (formaPagamento == FormaPagamento.DINHEIRO) {

            MovimentacaoCaixa movimentacao = new MovimentacaoCaixa();

            movimentacao.setCaixa(caixa);
            movimentacao.setEmpresa(empresaBloqueada);
            movimentacao.setUsuario(usuario);
            movimentacao.setValor(vendaSalva.getTotal());
            movimentacao.setTipo(TipoMovimentacaoCaixa.VENDA);
            movimentacao.setDescricao(
                    "Venda #" + vendaSalva.getId()
            );
            movimentacao.setData(LocalDateTime.now());

            movimentacaoCaixaRepository.save(movimentacao);
        }

        // PIX: registra entrada bancária.
        if (formaPagamento == FormaPagamento.PIX) {

            MovimentacaoBancariaRequest movimentacao =
                    new MovimentacaoBancariaRequest(
                            contaBancaria.getId(),
                            TipoMovimentacaoBancaria.ENTRADA,
                            vendaSalva.getTotal(),
                            "Recebimento PIX da venda #"
                                    + vendaSalva.getId(),
                            "VENDA-PIX-" + vendaSalva.getId()
                    );

            movimentacaoBancariaService.registrar(
                    movimentacao,
                    usuario
            );
        }

        // FIADO: registra conta a receber.
        if (formaPagamento == FormaPagamento.FIADO) {

            ContaReceber conta = new ContaReceber();

            conta.setVenda(vendaSalva);
            conta.setCliente(vendaSalva.getCliente());
            conta.setEmpresa(empresaBloqueada);
            conta.setValor(vendaSalva.getTotal());
            conta.setVencimento(request.getVencimento());
            conta.setStatus(StatusContaReceber.PENDENTE);

            contaReceberRepository.save(conta);
        }

        return vendaSalva;
    }

    /*
     * Confere se uma chave reutilizada representa
     * exatamente a mesma tentativa de venda.
     */
    private void validarReenvio(
            Venda existente,
            VendaRequest request,
            Map<Long, Integer> itensSolicitados,
            Long empresaId
    ) {

        if (existente.getFormaPagamento()
                != request.getFormaPagamento()) {
            throw chaveReutilizada();
        }

        Long clienteExistente = existente.getCliente() == null
                ? null
                : existente.getCliente().getId();

        if (!Objects.equals(
                clienteExistente,
                request.getClienteId()
        )) {
            throw chaveReutilizada();
        }

        Long contaExistente = existente.getContaBancaria() == null
                ? null
                : existente.getContaBancaria().getId();

        if (!Objects.equals(
                contaExistente,
                request.getContaBancariaId()
        )) {
            throw chaveReutilizada();
        }

        Map<Long, Integer> itensExistentes = new HashMap<>();

        for (ItemVenda item : existente.getItens()) {

            itensExistentes.merge(
                    item.getProduto().getId(),
                    item.getQuantidade(),
                    Math::addExact
            );
        }

        if (!itensExistentes.equals(itensSolicitados)) {
            throw chaveReutilizada();
        }

        if (existente.getFormaPagamento()
                == FormaPagamento.FIADO) {

            ContaReceber conta = contaReceberRepository
                    .findByVendaIdAndEmpresaId(
                            existente.getId(),
                            empresaId
                    )
                    .orElseThrow(() ->
                            new RegraNegocioException(
                                    "Conta a receber da venda não encontrada"
                            )
                    );

            if (!Objects.equals(
                    conta.getVencimento(),
                    request.getVencimento()
            )) {
                throw chaveReutilizada();
            }

        } else if (request.getVencimento() != null) {
            throw chaveReutilizada();
        }
    }

    private RegraNegocioException chaveReutilizada() {
        return new RegraNegocioException(
                "Esta chave de idempotência já foi utilizada em outra venda"
        );
    }

    public List<Venda> listarPorEmpresa(Long empresaId) {
        return vendaRepository.findByEmpresaId(empresaId);
    }

    public Venda buscarPorIdEEmpresa(
            Long id,
            Long empresaId
    ) {
        return vendaRepository
                .findByIdAndEmpresaId(id, empresaId)
                .orElse(null);
    }

    @Transactional
    public Venda cancelar(
            Long vendaId,
            Long empresaId,
            Usuario usuario
    ) {

        Venda venda = vendaRepository
                .buscarParaCancelar(vendaId, empresaId)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "Venda não encontrada"
                        )
                );

        if (venda.getStatus() == StatusVenda.CANCELADA) {
            throw new RegraNegocioException(
                    "Esta venda já está cancelada"
            );
        }

        FormaPagamento formaPagamento = venda.getFormaPagamento();

        // Cancela a conta a receber de uma venda fiada.
        if (formaPagamento == FormaPagamento.FIADO) {

            ContaReceber conta = contaReceberRepository
                    .findByVendaIdAndEmpresaId(
                            vendaId,
                            empresaId
                    )
                    .orElse(null);

            if (conta != null) {

                if (conta.getStatus() == StatusContaReceber.PAGO) {
                    throw new RegraNegocioException(
                            "Não é possível cancelar uma venda já recebida"
                    );
                }

                conta.setStatus(StatusContaReceber.CANCELADO);
                contaReceberRepository.save(conta);
            }
        }

        // Estorno de dinheiro no caixa físico.
        if (formaPagamento == FormaPagamento.DINHEIRO) {

            Caixa caixa = caixaRepository
                    .findByEmpresaIdAndStatus(
                            empresaId,
                            StatusCaixa.ABERTO
                    )
                    .orElseThrow(() ->
                            new RegraNegocioException(
                                    "É necessário abrir o caixa para estornar uma venda em dinheiro"
                            )
                    );

            MovimentacaoCaixa estorno = new MovimentacaoCaixa();

            estorno.setCaixa(caixa);
            estorno.setEmpresa(venda.getEmpresa());
            estorno.setUsuario(usuario);
            estorno.setValor(venda.getTotal());
            estorno.setTipo(TipoMovimentacaoCaixa.ESTORNO_VENDA);
            estorno.setDescricao(
                    "Estorno da venda #" + venda.getId()
            );
            estorno.setData(LocalDateTime.now());

            movimentacaoCaixaRepository.save(estorno);
        }

        // Estorno PIX na mesma conta bancária.
        if (formaPagamento == FormaPagamento.PIX) {

            if (venda.getContaBancaria() == null) {
                throw new RegraNegocioException(
                        "Esta venda não possui conta bancária vinculada"
                );
            }

            MovimentacaoBancariaRequest estorno =
                    new MovimentacaoBancariaRequest(
                            venda.getContaBancaria().getId(),
                            TipoMovimentacaoBancaria.SAIDA,
                            venda.getTotal(),
                            "Estorno PIX da venda #" + venda.getId(),
                            "ESTORNO-VENDA-PIX-" + venda.getId()
                    );

            movimentacaoBancariaService.registrar(
                    estorno,
                    usuario
            );
        }

        if (formaPagamento == FormaPagamento.CARTAO_DEBITO
                || formaPagamento == FormaPagamento.CARTAO_CREDITO) {
            throw new RegraNegocioException(
                    "Cancelamento de vendas antigas com cartão exige tratamento específico"
            );
        }

        // DEVOLVE OS PRODUTOS AO ESTOQUE,
        // INCLUSIVE QUANDO ESTIVEREM INATIVOS.
        for (ItemVenda item : venda.getItens()) {

            Produto produto = produtoRepository
                    .findComLockByIdAndEmpresaId(
                            item.getProduto().getId(),
                            empresaId
                    )
                    .orElseThrow(() ->
                            new RegraNegocioException(
                                    "Não foi possível devolver o produto ao estoque: "
                                            + item.getNomeProduto()
                            )
                    );

            produto.setEstoque(
                    produto.getEstoque() + item.getQuantidade()
            );
        }

        venda.setStatus(StatusVenda.CANCELADA);

        return vendaRepository.save(venda);
    }
}
