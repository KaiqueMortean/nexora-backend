package com.nexora.nexora.service;

import com.nexora.nexora.model.*;
import com.nexora.nexora.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.nexora.nexora.repository.ContaPagarRepository;

@Service
public class CompraService {

    private final CompraRepository compraRepository;
    private final ItemCompraRepository itemCompraRepository;
    private final ProdutoRepository produtoRepository;
    private final ContaPagarRepository contaPagarRepository;

    public CompraService(
            CompraRepository compraRepository,
            ItemCompraRepository itemCompraRepository,
            ProdutoRepository produtoRepository,
            ContaPagarRepository contaPagarRepository
    ) {
        this.compraRepository = compraRepository;
        this.itemCompraRepository = itemCompraRepository;
        this.produtoRepository = produtoRepository;
        this.contaPagarRepository = contaPagarRepository;
    }


    public Compra salvar(
            Compra compra,
            Empresa empresa
    ) {

        compra.setEmpresa(empresa);
        compra.setData(LocalDateTime.now());

        if (compra.getValorTotal() == null) {
            compra.setValorTotal(BigDecimal.ZERO);
        }

        return compraRepository.save(compra);
    }


    public ItemCompra adicionarItem(
            ItemCompra item
    ) {

        Produto produto = produtoRepository
                .findById(item.getProduto().getId())
                .orElse(null);


        if (produto == null) {
            return null;
        }


        // aumenta estoque
        produto.setEstoque(
                produto.getEstoque() + item.getQuantidade()
        );


        produtoRepository.save(produto);


        return itemCompraRepository.save(item);
    }


    public List<Compra> listarPorEmpresa(
            Long empresaId
    ) {

        return compraRepository
                .findByEmpresaIdAndAtivoTrue(empresaId);

    }


    public Compra buscarPorId(
            Long id,
            Long empresaId
    ) {

        return compraRepository
                .findByIdAndEmpresaIdAndAtivoTrue(
                        id,
                        empresaId
                )
                .orElse(null);

    }


    public boolean deletar(
            Long id,
            Long empresaId
    ) {

        Compra compra = buscarPorId(
                id,
                empresaId
        );


        if (compra == null) {
            return false;
        }


        compra.setAtivo(false);

        compraRepository.save(compra);

        return true;
    }
}