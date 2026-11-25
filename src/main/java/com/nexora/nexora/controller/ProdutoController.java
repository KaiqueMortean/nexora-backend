
package com.nexora.nexora.controller;

import com.nexora.nexora.dto.ProdutoResponse;
import com.nexora.nexora.model.Produto;
import com.nexora.nexora.model.Usuario;
import com.nexora.nexora.service.ProdutoService;
import com.nexora.nexora.service.UsuarioService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoService produtoService;
    private final UsuarioService usuarioService;

    public ProdutoController(
            ProdutoService produtoService,
            UsuarioService usuarioService
    ) {
        this.produtoService = produtoService;
        this.usuarioService = usuarioService;
    }

    // SOMENTE ADMIN PODE CADASTRAR PRODUTO
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ProdutoResponse> salvar(
            @Valid @RequestBody Produto produto,
            Authentication authentication
    ) {

        String email = authentication.getName();

        Usuario usuario = usuarioService.buscarPorEmail(email);

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        Produto produtoSalvo = produtoService.salvar(
                produto,
                usuario.getEmpresa()
        );

        return ResponseEntity
                .status(201)
                .body(toResponse(produtoSalvo));
    }

    // ADMIN E VENDEDOR PODEM LISTAR
    @GetMapping
    public ResponseEntity<List<ProdutoResponse>> listar(
            Authentication authentication
    ) {

        String email = authentication.getName();

        Usuario usuario = usuarioService.buscarPorEmail(email);

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        List<ProdutoResponse> produtos = produtoService
                .listarPorEmpresa(usuario.getEmpresa().getId())
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(produtos);
    }

    // ADMIN E VENDEDOR PODEM CONSULTAR
    @GetMapping("/{id}")
    public ResponseEntity<ProdutoResponse> buscarPorId(
            @PathVariable Long id,
            Authentication authentication
    ) {

        String email = authentication.getName();

        Usuario usuario = usuarioService.buscarPorEmail(email);

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        Produto produto = produtoService.buscarPorIdEEmpresa(
                id,
                usuario.getEmpresa().getId()
        );

        if (produto == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(toResponse(produto));
    }

    // SOMENTE ADMIN PODE ALTERAR
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<ProdutoResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody Produto produto,
            Authentication authentication
    ) {

        String email = authentication.getName();

        Usuario usuario = usuarioService.buscarPorEmail(email);

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        Produto produtoAtualizado = produtoService.atualizar(
                id,
                produto,
                usuario.getEmpresa()
        );

        if (produtoAtualizado == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(toResponse(produtoAtualizado));
    }

    // SOMENTE ADMIN PODE DESATIVAR
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(
            @PathVariable Long id,
            Authentication authentication
    ) {

        String email = authentication.getName();

        Usuario usuario = usuarioService.buscarPorEmail(email);

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        boolean deletado = produtoService.deletar(
                id,
                usuario.getEmpresa().getId()
        );

        if (!deletado) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    // CONVERTE ENTIDADE PARA RESPOSTA DA API
    private ProdutoResponse toResponse(Produto produto) {
        return new ProdutoResponse(
                produto.getId(),
                produto.getNome(),
                produto.getPreco(),
                produto.getEstoque(),
                produto.getAtivo()
        );
    }
}
