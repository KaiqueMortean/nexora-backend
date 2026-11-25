
package com.nexora.nexora.controller;

import com.nexora.nexora.dto.FluxoCaixaResponse;
import com.nexora.nexora.model.Usuario;
import com.nexora.nexora.service.FluxoCaixaService;
import com.nexora.nexora.service.UsuarioService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/relatorios/fluxo-caixa")
public class FluxoCaixaController {

    private final FluxoCaixaService fluxoCaixaService;
    private final UsuarioService usuarioService;

    public FluxoCaixaController(
            FluxoCaixaService fluxoCaixaService,
            UsuarioService usuarioService
    ) {
        this.fluxoCaixaService = fluxoCaixaService;
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public ResponseEntity<FluxoCaixaResponse> gerarRelatorio(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate inicio,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fim,

            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        FluxoCaixaResponse relatorio =
                fluxoCaixaService.gerarRelatorio(
                        usuario.getEmpresa().getId(),
                        inicio,
                        fim
                );

        return ResponseEntity.ok(relatorio);
    }
}
