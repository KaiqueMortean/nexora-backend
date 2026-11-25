
package com.nexora.nexora.service;

import com.nexora.nexora.model.Cliente;
import com.nexora.nexora.model.Empresa;
import com.nexora.nexora.repository.ClienteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    public Cliente salvar(Cliente cliente, Empresa empresa) {

        cliente.setEmpresa(empresa);
        cliente.setAtivo(true);

        return repository.save(cliente);
    }

    public List<Cliente> listarPorEmpresa(Long empresaId) {

        return repository.findByEmpresaIdAndAtivoTrue(empresaId);
    }

    public Cliente buscarPorIdEEmpresa(Long id, Long empresaId) {

        return repository
                .findByIdAndEmpresaIdAndAtivoTrue(id, empresaId)
                .orElse(null);
    }

    public Cliente atualizar(
            Long id,
            Cliente cliente,
            Empresa empresa
    ) {

        Cliente clienteExistente = repository
                .findByIdAndEmpresaIdAndAtivoTrue(
                        id,
                        empresa.getId()
                )
                .orElse(null);

        if (clienteExistente == null) {
            return null;
        }

        clienteExistente.setNome(cliente.getNome());
        clienteExistente.setCpfCnpj(cliente.getCpfCnpj());
        clienteExistente.setTelefone(cliente.getTelefone());
        clienteExistente.setEmail(cliente.getEmail());

        return repository.save(clienteExistente);
    }

    public boolean deletar(Long id, Long empresaId) {

        Cliente cliente = repository
                .findByIdAndEmpresaIdAndAtivoTrue(
                        id,
                        empresaId
                )
                .orElse(null);

        if (cliente == null) {
            return false;
        }

        cliente.setAtivo(false);

        repository.save(cliente);

        return true;
    }
}
