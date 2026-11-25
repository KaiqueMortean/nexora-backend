package com.nexora.nexora.service;

import com.nexora.nexora.model.Empresa;
import com.nexora.nexora.exception.CnpjJaCadastradoException;
import com.nexora.nexora.repository.EmpresaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmpresaService {

    private final EmpresaRepository repository;


    public EmpresaService(EmpresaRepository repository) {
        this.repository = repository;
    }


    public Empresa salvar(Empresa empresa) {

        if (repository.existsByCnpj(empresa.getCnpj())) {
            throw new CnpjJaCadastradoException("CNPJ já cadastrado");
        }

        return repository.save(empresa);
    }


    public List<Empresa> listar(){
        return repository.findAll();
    }

    public Empresa buscarPorId(Long id){
        return repository.findById(id).orElse(null);
    }

    public Empresa atualizar(Long id, Empresa empresa) {

        Empresa empresaExistente = repository.findById(id).orElse(null);

        if (empresaExistente == null) {
            return null;
        }

        if (repository.existsByCnpjAndIdNot(empresa.getCnpj(), id)) {
            throw new CnpjJaCadastradoException("CNPJ já cadastrado");
        }

        empresaExistente.setNome(empresa.getNome());
        empresaExistente.setCnpj(empresa.getCnpj());
        empresaExistente.setTelefone(empresa.getTelefone());
        empresaExistente.setEmail(empresa.getEmail());

        return repository.save(empresaExistente);
    }

    public boolean deletar(Long id) {

        if (!repository.existsById(id)) {
            return false;
        }

        repository.deleteById(id);
        return true;
    }
}