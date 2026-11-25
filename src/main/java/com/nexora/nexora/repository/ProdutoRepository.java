
package com.nexora.nexora.repository;

import com.nexora.nexora.model.Produto;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    // LISTAR TODOS OS PRODUTOS DA EMPRESA
    List<Produto> findByEmpresaId(Long empresaId);

    // LISTAR SOMENTE PRODUTOS ATIVOS
    List<Produto> findByEmpresaIdAndAtivoTrue(Long empresaId);

    // BUSCAR PRODUTO ATIVO
    Optional<Produto> findByIdAndEmpresaIdAndAtivoTrue(
            Long id,
            Long empresaId
    );

    // BUSCAR PRODUTO ATIVO OU INATIVO
    Optional<Produto> findByIdAndEmpresaId(
            Long id,
            Long empresaId
    );

    // BLOQUEAR PRODUTO ATIVO DURANTE A VENDA
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Produto> findComLockByIdAndEmpresaIdAndAtivoTrue(
            Long id,
            Long empresaId
    );

    // BLOQUEAR PRODUTO ATIVO OU INATIVO
    // UTILIZADO NO CANCELAMENTO DE VENDAS
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Produto> findComLockByIdAndEmpresaId(
            Long id,
            Long empresaId
    );

}
