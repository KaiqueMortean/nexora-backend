
package com.nexora.nexora.controller;

import com.nexora.nexora.dto.MovimentacaoBancariaRequest;
import com.nexora.nexora.dto.MovimentacaoBancariaResponse;
import com.nexora.nexora.model.Usuario;
import com.nexora.nexora.service.MovimentacaoBancariaService;
import com.nexora.nexora.service.UsuarioService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/movimentacoes-bancarias")
public class MovimentacaoBancariaController {

    private final MovimentacaoBancariaService movimentacaoService;
    private final UsuarioService usuarioService;

    public MovimentacaoBancariaController(
            MovimentacaoBancariaService movimentacaoService,
            UsuarioService usuarioService
    ) {
        this.movimentacaoService = movimentacaoService;
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<MovimentacaoBancariaResponse> registrar(
            @Valid @RequestBody MovimentacaoBancariaRequest request,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        MovimentacaoBancariaResponse movimentacao =
                movimentacaoService.registrar(request, usuario);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(movimentacao);
    }

    @GetMapping("/conta/{contaId}")
    public ResponseEntity<List<MovimentacaoBancariaResponse>> listar(
            @PathVariable Long contaId,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
                movimentacaoService.listar(
                        contaId,
                        usuario.getEmpresa().getId()
                )
        );
    }

    @GetMapping("/conta/{contaId}/saldo")
    public ResponseEntity<Map<String, Object>> consultarSaldo(
            @PathVariable Long contaId,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        Long empresaId = usuario.getEmpresa().getId();

        BigDecimal saldo = movimentacaoService.calcularSaldo(
                contaId,
                empresaId
        );

        return ResponseEntity.ok(
                Map.of(
                        "contaBancariaId", contaId,
                        "saldoAtual", saldo
                )
        );
    }
}
