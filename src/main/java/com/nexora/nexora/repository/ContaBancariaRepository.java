
package com.nexora.nexora.repository;

import com.nexora.nexora.model.ContaBancaria;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ContaBancariaRepository
        extends JpaRepository<ContaBancaria, Long> {

    List<ContaBancaria> findByEmpresaIdOrderByIdDesc(
            Long empresaId
    );

    Optional<ContaBancaria> findByIdAndEmpresaId(
            Long id,
            Long empresaId
    );

    List<ContaBancaria> findByEmpresaIdAndAtivaTrueOrderByIdDesc(
            Long empresaId
    );

    // Bloqueia a conta durante operações financeiras.
    // Deve ser utilizado dentro de uma transação.

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT c
            FROM ContaBancaria c
            WHERE c.id = :contaId
              AND c.empresa.id = :empresaId
            """)
    Optional<ContaBancaria> buscarParaMovimentar(
            @Param("contaId") Long contaId,
            @Param("empresaId") Long empresaId
    );
}
