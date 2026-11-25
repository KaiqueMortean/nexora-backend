package com.nexora.nexora.controller;

import com.nexora.nexora.model.Empresa;
import com.nexora.nexora.model.Usuario;
import com.nexora.nexora.service.EmpresaService;
import com.nexora.nexora.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/empresas")
public class EmpresaController {

    private final EmpresaService service;
    private final UsuarioService usuarioService;

    public EmpresaController(
            EmpresaService service,
            UsuarioService usuarioService
    ) {
        this.service = service;
        this.usuarioService = usuarioService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<Empresa> salvar(
            @Valid @RequestBody Empresa empresa
    ) {

        Empresa empresaSalva = service.salvar(empresa);

        return ResponseEntity
                .status(201)
                .body(empresaSalva);
    }

    @GetMapping("/minha")
    public ResponseEntity<Empresa> minhaEmpresa(
            Authentication authentication
    ) {

        String email = authentication.getName();

        Usuario usuario = usuarioService.buscarPorEmail(email);

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
                usuario.getEmpresa()
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/minha")
    public ResponseEntity<Empresa> atualizarMinhaEmpresa(
            @Valid @RequestBody Empresa empresa,
            Authentication authentication
    ) {

        String email = authentication.getName();

        Usuario usuario = usuarioService.buscarPorEmail(email);

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        Long empresaId = usuario
                .getEmpresa()
                .getId();

        Empresa empresaAtualizada = service.atualizar(
                empresaId,
                empresa
        );

        if (empresaAtualizada == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
                empresaAtualizada
        );
    }
}