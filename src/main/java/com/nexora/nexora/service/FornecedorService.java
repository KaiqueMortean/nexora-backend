package com.nexora.nexora.service;

import com.nexora.nexora.model.Empresa;
import com.nexora.nexora.model.Fornecedor;
import com.nexora.nexora.repository.FornecedorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FornecedorService {

    private final FornecedorRepository repository;

    public FornecedorService(FornecedorRepository repository) {
        this.repository = repository;
    }

    public Fornecedor salvar(
            Fornecedor fornecedor,
            Empresa empresa
    ) {

        fornecedor.setEmpresa(empresa);

        return repository.save(fornecedor);
    }

    public List<Fornecedor> listarPorEmpresa(Long empresaId) {
        return repository.findByEmpresaIdAndAtivoTrue(empresaId);
    }

    public Fornecedor buscarPorIdEEmpresa(
            Long id,
            Long empresaId
    ) {

        return repository
                .findByIdAndEmpresaIdAndAtivoTrue(id, empresaId)
                .orElse(null);
    }

    public Fornecedor atualizar(
            Long id,
            Fornecedor fornecedor,
            Empresa empresa
    ) {

        Fornecedor fornecedorExistente = repository
                .findByIdAndEmpresaIdAndAtivoTrue(
                        id,
                        empresa.getId()
                )
                .orElse(null);

        if (fornecedorExistente == null) {
            return null;
        }

        fornecedorExistente.setNome(fornecedor.getNome());
        fornecedorExistente.setCnpj(fornecedor.getCnpj());
        fornecedorExistente.setTelefone(fornecedor.getTelefone());
        fornecedorExistente.setEmail(fornecedor.getEmail());
        fornecedorExistente.setEndereco(fornecedor.getEndereco());
        fornecedorExistente.setObservacoes(
                fornecedor.getObservacoes()
        );

        return repository.save(fornecedorExistente);
    }

    public boolean deletar(
            Long id,
            Long empresaId
    ) {

        Fornecedor fornecedor = repository
                .findByIdAndEmpresaIdAndAtivoTrue(
                        id,
                        empresaId
                )
                .orElse(null);

        if (fornecedor == null) {
            return false;
        }

        fornecedor.setAtivo(false);

        repository.save(fornecedor);

        return true;
    }
}