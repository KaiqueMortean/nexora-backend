package com.nexora.nexora.controller;

import com.nexora.nexora.dto.FornecedorResponse;
import com.nexora.nexora.model.Fornecedor;
import com.nexora.nexora.model.Usuario;
import com.nexora.nexora.service.FornecedorService;
import com.nexora.nexora.service.UsuarioService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.nexora.nexora.dto.FornecedorRequest;

import java.util.List;

@RestController
@RequestMapping("/fornecedores")
public class FornecedorController {

    private final FornecedorService fornecedorService;
    private final UsuarioService usuarioService;

    public FornecedorController(
            FornecedorService fornecedorService,
            UsuarioService usuarioService
    ) {
        this.fornecedorService = fornecedorService;
        this.usuarioService = usuarioService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<FornecedorResponse> salvar(
            @Valid @RequestBody FornecedorRequest request,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(authentication.getName());

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        Fornecedor salvo = fornecedorService.salvar(
                toEntity(request),
                usuario.getEmpresa()
        );

        return ResponseEntity
                .status(201)
                .body(toResponse(salvo));
    }

    @GetMapping
    public ResponseEntity<List<FornecedorResponse>> listar(
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(authentication.getName());

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        List<FornecedorResponse> fornecedores = fornecedorService
                .listarPorEmpresa(usuario.getEmpresa().getId())
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(fornecedores);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FornecedorResponse> buscar(
            @PathVariable Long id,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(authentication.getName());

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        Fornecedor fornecedor = fornecedorService.buscarPorIdEEmpresa(
                id,
                usuario.getEmpresa().getId()
        );

        if (fornecedor == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(toResponse(fornecedor));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<FornecedorResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody FornecedorRequest request,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(authentication.getName());

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        Fornecedor atualizado = fornecedorService.atualizar(
                id,
                toEntity(request),
                usuario.getEmpresa()
        );

        if (atualizado == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(toResponse(atualizado));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(
            @PathVariable Long id,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(authentication.getName());

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        boolean deletado = fornecedorService.deletar(
                id,
                usuario.getEmpresa().getId()
        );

        if (!deletado) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    private FornecedorResponse toResponse(
            Fornecedor fornecedor
    ) {

        return new FornecedorResponse(
                fornecedor.getId(),
                fornecedor.getNome(),
                fornecedor.getCnpj(),
                fornecedor.getTelefone(),
                fornecedor.getEmail(),
                fornecedor.getEndereco(),
                fornecedor.getObservacoes()
        );
    }

    private Fornecedor toEntity(FornecedorRequest request) {

        Fornecedor fornecedor = new Fornecedor();

        fornecedor.setNome(request.nome());
        fornecedor.setCnpj(request.cnpj());
        fornecedor.setTelefone(request.telefone());
        fornecedor.setEmail(request.email());
        fornecedor.setEndereco(request.endereco());
        fornecedor.setObservacoes(request.observacoes());

        return fornecedor;
    }
}