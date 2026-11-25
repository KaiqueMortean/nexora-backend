package com.nexora.nexora.repository;

import com.nexora.nexora.model.Compra;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CompraRepository extends JpaRepository<Compra, Long> {

    List<Compra> findByEmpresaIdAndAtivoTrue(Long empresaId);

    Optional<Compra> findByIdAndEmpresaIdAndAtivoTrue(
            Long id,
            Long empresaId
    );
}