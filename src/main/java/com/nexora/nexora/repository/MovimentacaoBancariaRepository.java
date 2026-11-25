
package com.nexora.nexora.repository;

import com.nexora.nexora.model.MovimentacaoBancaria;
import com.nexora.nexora.model.TipoMovimentacaoBancaria;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MovimentacaoBancariaRepository
        extends JpaRepository<MovimentacaoBancaria, Long> {

    // LISTAR MOVIMENTAÇÕES DE UMA CONTA

    List<MovimentacaoBancaria>
    findByContaBancariaIdAndEmpresaIdOrderByDataDescIdDesc(
            Long contaBancariaId,
            Long empresaId
    );

    // LISTAR MOVIMENTAÇÕES POR PERÍODO

    @Query("""
            SELECT m
            FROM MovimentacaoBancaria m
            WHERE m.contaBancaria.id = :contaId
              AND m.empresa.id = :empresaId
              AND m.data >= :inicio
              AND m.data < :fimExclusivo
            ORDER BY m.data ASC, m.id ASC
            """)
    List<MovimentacaoBancaria> buscarPorPeriodo(
            @Param("contaId") Long contaId,
            @Param("empresaId") Long empresaId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fimExclusivo") LocalDateTime fimExclusivo
    );

    // SOMAR MOVIMENTAÇÕES POR TIPO

    @Query("""
            SELECT COALESCE(SUM(m.valor), 0)
            FROM MovimentacaoBancaria m
            WHERE m.contaBancaria.id = :contaId
              AND m.empresa.id = :empresaId
              AND m.tipo = :tipo
            """)
    BigDecimal somarPorTipo(
            @Param("contaId") Long contaId,
            @Param("empresaId") Long empresaId,
            @Param("tipo") TipoMovimentacaoBancaria tipo
    );

    // CONSULTAR LANÇAMENTOS DE UMA TRANSFERÊNCIA

    List<MovimentacaoBancaria>
    findByTransferenciaIdAndEmpresaId(
            String transferenciaId,
            Long empresaId
    );

    // LOCALIZAR UMA OPERAÇÃO PELA CHAVE DE IDEMPOTÊNCIA

    Optional<MovimentacaoBancaria>
    findByEmpresaIdAndChaveIdempotencia(
            Long empresaId,
            String chaveIdempotencia
    );
}
