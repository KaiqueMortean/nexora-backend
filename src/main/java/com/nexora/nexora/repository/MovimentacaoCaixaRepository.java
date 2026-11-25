
package com.nexora.nexora.repository;

import com.nexora.nexora.model.MovimentacaoCaixa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface MovimentacaoCaixaRepository
        extends JpaRepository<MovimentacaoCaixa, Long> {

    // 1. LISTAR MOVIMENTAÇÕES DE UM CAIXA

    List<MovimentacaoCaixa> findByCaixaIdOrderByDataDesc(
            Long caixaId
    );

    // 2. LISTAR MOVIMENTAÇÕES DE UMA EMPRESA POR PERÍODO

    @Query("""
            SELECT m
            FROM MovimentacaoCaixa m
            WHERE m.empresa.id = :empresaId
              AND m.data >= :inicio
              AND m.data < :fimExclusivo
            ORDER BY m.data ASC, m.id ASC
            """)
    List<MovimentacaoCaixa> buscarPorEmpresaEPeriodo(
            @Param("empresaId") Long empresaId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fimExclusivo") LocalDateTime fimExclusivo
    );

}
