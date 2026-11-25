package com.nexora.nexora.repository;

import com.nexora.nexora.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    List<Cliente> findByEmpresaId(Long empresaId);

    Optional<Cliente> findByIdAndEmpresaId(Long id, Long empresaId);

    List<Cliente> findByEmpresaIdAndAtivoTrue(Long empresaId);

    Optional<Cliente> findByIdAndEmpresaIdAndAtivoTrue(
            Long id,
            Long empresaId
    );
}
