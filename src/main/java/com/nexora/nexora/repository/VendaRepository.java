
package com.nexora.nexora.repository;

import com.nexora.nexora.dto.ProdutoMaisVendidoResponse;
import com.nexora.nexora.model.Venda;
import com.nexora.nexora.model.StatusVenda;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface VendaRepository extends JpaRepository<Venda, Long> {

    List<Venda> findByEmpresaId(Long empresaId);

    Optional<Venda> findByIdAndEmpresaId(
            Long id,
            Long empresaId
    );

    // Busca uma venda pela chave de idempotência da empresa.
    Optional<Venda> findByEmpresaIdAndChaveIdempotencia(
            Long empresaId,
            String chaveIdempotencia
    );

    // Bloqueia a venda durante o cancelamento.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT v
            FROM Venda v
            WHERE v.id = :id
              AND v.empresa.id = :empresaId
            """)
    Optional<Venda> buscarParaCancelar(
            @Param("id") Long id,
            @Param("empresaId") Long empresaId
    );

    // VENDAS POR PERÍODO

    @Query("""
            SELECT v
            FROM Venda v
            WHERE v.empresa.id = :empresaId
              AND v.status = :status
              AND v.data >= :inicio
              AND v.data < :fim
            ORDER BY v.data DESC
            """)
    List<Venda> buscarVendasPorPeriodo(
            @Param("empresaId") Long empresaId,
            @Param("status") StatusVenda status,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim
    );

    // PRODUTOS MAIS VENDIDOS

    @Query("""
            SELECT new com.nexora.nexora.dto.ProdutoMaisVendidoResponse(
                i.produto.id,
                i.nomeProduto,
                SUM(i.quantidade),
                SUM(i.subtotal)
            )
            FROM ItemVenda i
            JOIN i.venda v
            WHERE v.empresa.id = :empresaId
              AND v.status = :status
              AND v.data >= :inicio
              AND v.data < :fim
            GROUP BY i.produto.id, i.nomeProduto
            ORDER BY SUM(i.quantidade) DESC
            """)
    List<ProdutoMaisVendidoResponse> buscarProdutosMaisVendidos(
            @Param("empresaId") Long empresaId,
            @Param("status") StatusVenda status,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim
    );
}
