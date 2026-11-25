package com.nexora.nexora.service;

import com.nexora.nexora.repository.ProdutoRepository;
import org.springframework.stereotype.Service;

import com.nexora.nexora.model.Empresa;
import com.nexora.nexora.model.Produto;
import java.util.List;

@Service
public class ProdutoService {

    private final ProdutoRepository repository;

    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;

    }

    public Produto salvar(Produto produto, Empresa empresa) {

        produto.setEmpresa(empresa);

        return repository.save(produto);
    }

    public List<Produto> listarPorEmpresa(Long empresaId) {
        return repository.findByEmpresaIdAndAtivoTrue(empresaId);
    }

    public Produto buscarPorIdEEmpresa(Long id, Long empresaId) {

        return repository.findByIdAndEmpresaId(id, empresaId)
                .orElse(null);
    }

    public Produto atualizar(
            Long id,
            Produto produto,
            Empresa empresa
    ) {

        Produto produtoExistente = repository
                .findByIdAndEmpresaId(id, empresa.getId())
                .orElse(null);

        if (produtoExistente == null) {
            return null;
        }

        produtoExistente.setNome(produto.getNome());
        produtoExistente.setPreco(produto.getPreco());
        produtoExistente.setEstoque(produto.getEstoque());

        return repository.save(produtoExistente);
    }

    public boolean deletar(Long id, Long empresaId) {

        Produto produto = repository
                .findByIdAndEmpresaId(id, empresaId)
                .orElse(null);

        if (produto == null) {
            return false;
        }

        produto.setAtivo(false);
        repository.save(produto);

        return true;
    }
}
