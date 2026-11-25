package com.nexora.nexora.controller;

import com.nexora.nexora.service.UsuarioService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.nexora.nexora.model.Usuario;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;
import com.nexora.nexora.dto.LoginRequest;
import com.nexora.nexora.dto.LoginResponse;
import com.nexora.nexora.service.JwtService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    private final JwtService jwtService;

    public UsuarioController(UsuarioService service, JwtService jwtService) {
        this.service = service;
        this.jwtService = jwtService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<Usuario> salvar(
            @Valid @RequestBody Usuario usuario,
            Authentication authentication
    ) {

        String emailLogado = authentication.getName();

        Usuario usuarioLogado = service.buscarPorEmail(emailLogado);

        if (usuarioLogado == null || usuarioLogado.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        Usuario usuarioSalvo = service.salvarNaEmpresa(
                usuario,
                usuarioLogado.getEmpresa()
        );

        return ResponseEntity.status(201).body(usuarioSalvo);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {

        Usuario usuario = service.autenticar(
                loginRequest.getEmail(),
                loginRequest.getSenha()
        );

        if (usuario == null) {
            return ResponseEntity.status(401).build();
        }

        String token = jwtService.gerarToken(usuario.getEmail());

        return ResponseEntity.ok(new LoginResponse(token));
    }

    @GetMapping("/me")
    public ResponseEntity<Usuario> usuarioLogado(Authentication authentication) {

        String email = authentication.getName();

        Usuario usuario = service.buscarPorEmail(email);

        if (usuario == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(usuario);
    }

}