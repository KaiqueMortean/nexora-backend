
package com.nexora.nexora.repository;

import com.nexora.nexora.model.ContaPagar;
import com.nexora.nexora.model.StatusContaPagar;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

public interface ContaPagarRepository
        extends JpaRepository<ContaPagar, Long> {

    // LISTAR CONTAS DE UMA EMPRESA

    List<ContaPagar> findByEmpresaIdOrderByDataVencimentoAsc(
            Long empresaId
    );

    // BUSCAR CONTA POR ID E EMPRESA

    Optional<ContaPagar> findByIdAndEmpresaId(
            Long id,
            Long empresaId
    );

    // FILTRAR CONTAS POR STATUS

    List<ContaPagar> findByEmpresaIdAndStatusOrderByDataVencimentoAsc(
            Long empresaId,
            StatusContaPagar status
    );

    // BLOQUEAR REGISTRO DURANTE O PAGAMENTO

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT c
            FROM ContaPagar c
            WHERE c.id = :id
              AND c.empresa.id = :empresaId
            """)
    Optional<ContaPagar> findComLockByIdAndEmpresaId(
            @Param("id") Long id,
            @Param("empresaId") Long empresaId
    );
}
