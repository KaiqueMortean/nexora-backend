
package com.nexora.nexora.controller;

import com.nexora.nexora.dto.DashboardResponse;
import com.nexora.nexora.model.Usuario;
import com.nexora.nexora.service.DashboardService;
import com.nexora.nexora.service.UsuarioService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final UsuarioService usuarioService;

    public DashboardController(
            DashboardService dashboardService,
            UsuarioService usuarioService
    ) {
        this.dashboardService = dashboardService;
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public ResponseEntity<DashboardResponse> buscarDashboard(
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

        DashboardResponse dashboard =
                dashboardService.gerarDashboard(
                        usuario.getEmpresa().getId(),
                        inicio,
                        fim
                );

        return ResponseEntity.ok(dashboard);
    }
}
