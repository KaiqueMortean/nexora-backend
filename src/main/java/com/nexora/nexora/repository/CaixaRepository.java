
package com.nexora.nexora.repository;

import com.nexora.nexora.model.Caixa;
import com.nexora.nexora.model.StatusCaixa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CaixaRepository extends JpaRepository<Caixa, Long> {

    // 1. BUSCAR CAIXA ABERTO DA EMPRESA

    Optional<Caixa> findByEmpresaIdAndStatus(
            Long empresaId,
            StatusCaixa status
    );

    // 2. HISTÓRICO DE CAIXAS DA EMPRESA

    List<Caixa> findByEmpresaIdOrderByDataAberturaDesc(
            Long empresaId
    );

    // 3. CAIXAS ABERTOS DENTRO DE UM PERÍODO

    @Query("""
            SELECT c
            FROM Caixa c
            WHERE c.empresa.id = :empresaId
              AND c.dataAbertura >= :inicio
              AND c.dataAbertura < :fimExclusivo
            ORDER BY c.dataAbertura ASC, c.id ASC
            """)
    List<Caixa> buscarAberturasPorEmpresaEPeriodo(
            @Param("empresaId") Long empresaId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fimExclusivo") LocalDateTime fimExclusivo
    );

}
