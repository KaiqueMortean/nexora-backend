package com.nexora.nexora.repository;

import com.nexora.nexora.model.Fornecedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FornecedorRepository extends JpaRepository<Fornecedor, Long> {

    List<Fornecedor> findByEmpresaIdAndAtivoTrue(Long empresaId);

    Optional<Fornecedor> findByIdAndEmpresaIdAndAtivoTrue(
            Long id,
            Long empresaId
    );
}