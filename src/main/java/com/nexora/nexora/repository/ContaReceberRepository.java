
package com.nexora.nexora.repository;

import com.nexora.nexora.model.ContaReceber;
import com.nexora.nexora.model.StatusContaReceber;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ContaReceberRepository
        extends JpaRepository<ContaReceber, Long> {

    List<ContaReceber> findByEmpresaId(Long empresaId);

    Optional<ContaReceber> findByIdAndEmpresaId(
            Long id,
            Long empresaId
    );

    // Bloqueia a conta durante o pagamento.
    // Impede dois pagamentos simultâneos da mesma conta.

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT c
            FROM ContaReceber c
            WHERE c.id = :id
            AND c.empresa.id = :empresaId
            """)
    Optional<ContaReceber> findComLockByIdAndEmpresaId(
            @Param("id") Long id,
            @Param("empresaId") Long empresaId
    );

    List<ContaReceber> findByEmpresaIdAndStatus(
            Long empresaId,
            StatusContaReceber status
    );

    Optional<ContaReceber> findByVendaIdAndEmpresaId(
            Long vendaId,
            Long empresaId
    );
}
