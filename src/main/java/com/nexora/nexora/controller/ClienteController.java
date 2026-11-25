package com.nexora.nexora.controller;

import com.nexora.nexora.dto.ClienteResponse;
import com.nexora.nexora.model.Cliente;
import com.nexora.nexora.model.Usuario;
import com.nexora.nexora.service.ClienteService;
import com.nexora.nexora.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;
    private final UsuarioService usuarioService;

    public ClienteController(
            ClienteService clienteService,
            UsuarioService usuarioService
    ) {
        this.clienteService = clienteService;
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<ClienteResponse> salvar(
            @Valid @RequestBody Cliente cliente,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        Cliente salvo = clienteService.salvar(
                cliente,
                usuario.getEmpresa()
        );

        return ResponseEntity.status(201).body(toResponse(salvo));
    }

    @GetMapping
    public ResponseEntity<List<ClienteResponse>> listar(
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        List<ClienteResponse> clientes = clienteService
                .listarPorEmpresa(usuario.getEmpresa().getId())
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(clientes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponse> buscar(
            @PathVariable Long id,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        Cliente cliente = clienteService.buscarPorIdEEmpresa(
                id,
                usuario.getEmpresa().getId()
        );

        if (cliente == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(toResponse(cliente));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody Cliente cliente,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        Cliente atualizado = clienteService.atualizar(
                id,
                cliente,
                usuario.getEmpresa()
        );

        if (atualizado == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(toResponse(atualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(
            @PathVariable Long id,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        boolean deletado = clienteService.deletar(
                id,
                usuario.getEmpresa().getId()
        );

        if (!deletado) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    private ClienteResponse toResponse(Cliente cliente) {
        return new ClienteResponse(
                cliente.getId(),
                cliente.getNome(),
                cliente.getCpfCnpj(),
                cliente.getTelefone(),
                cliente.getEmail()
        );
    }
}