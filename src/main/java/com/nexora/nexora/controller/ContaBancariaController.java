
package com.nexora.nexora.controller;

import com.nexora.nexora.dto.ContaBancariaRequest;
import com.nexora.nexora.dto.ContaBancariaResponse;
import com.nexora.nexora.model.Usuario;
import com.nexora.nexora.service.ContaBancariaService;
import com.nexora.nexora.service.UsuarioService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/contas-bancarias")
public class ContaBancariaController {

    private final ContaBancariaService contaBancariaService;
    private final UsuarioService usuarioService;

    public ContaBancariaController(
            ContaBancariaService contaBancariaService,
            UsuarioService usuarioService
    ) {
        this.contaBancariaService = contaBancariaService;
        this.usuarioService = usuarioService;
    }

    // 1. CADASTRAR CONTA BANCÁRIA

    @PostMapping
    public ResponseEntity<ContaBancariaResponse> cadastrar(
            @Valid @RequestBody ContaBancariaRequest request,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        ContaBancariaResponse conta =
                contaBancariaService.cadastrar(request, usuario);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(conta);
    }

    // 2. LISTAR CONTAS BANCÁRIAS

    @GetMapping
    public ResponseEntity<List<ContaBancariaResponse>> listar(
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
                contaBancariaService.listar(
                        usuario.getEmpresa().getId()
                )
        );
    }

    // 3. BUSCAR CONTA BANCÁRIA PELO ID

    @GetMapping("/{id}")
    public ResponseEntity<ContaBancariaResponse> buscarPorId(
            @PathVariable Long id,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
                contaBancariaService.buscarPorId(
                        id,
                        usuario.getEmpresa().getId()
                )
        );
    }
}
