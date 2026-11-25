
package com.nexora.nexora.controller;

import com.nexora.nexora.dto.ContaPagarRequest;
import com.nexora.nexora.dto.ContaPagarResponse;
import com.nexora.nexora.model.Usuario;
import com.nexora.nexora.service.ContaPagarService;
import com.nexora.nexora.service.UsuarioService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.nexora.nexora.model.StatusContaPagar;
import com.nexora.nexora.dto.ResumoContasPagarResponse;

@RestController
@RequestMapping("/contas-pagar")
public class ContaPagarController {

    private final ContaPagarService contaPagarService;
    private final UsuarioService usuarioService;

    public ContaPagarController(
            ContaPagarService contaPagarService,
            UsuarioService usuarioService
    ) {
        this.contaPagarService = contaPagarService;
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<ContaPagarResponse> cadastrar(
            @Valid @RequestBody ContaPagarRequest request,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        ContaPagarResponse conta =
                contaPagarService.cadastrar(request, usuario);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(conta);
    }


    @GetMapping
    public ResponseEntity<List<ContaPagarResponse>> listar(
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        List<ContaPagarResponse> contas =
                contaPagarService.listarPorEmpresa(
                        usuario.getEmpresa().getId()
                );

        return ResponseEntity.ok(contas);
    }


    @GetMapping("/{id}")
    public ResponseEntity<ContaPagarResponse> buscarPorId(
            @PathVariable Long id,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        ContaPagarResponse conta = contaPagarService.buscarPorId(
                id,
                usuario.getEmpresa().getId()
        );

        return ResponseEntity.ok(conta);
    }


    @PostMapping("/{id}/pagar")
    public ResponseEntity<ContaPagarResponse> pagar(
            @PathVariable Long id,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        ContaPagarResponse contaPaga = contaPagarService.pagar(
                id,
                usuario.getEmpresa().getId(),
                usuario
        );

        return ResponseEntity.ok(contaPaga);
    }

    @PostMapping("/{id}/cancelar")
    public ResponseEntity<ContaPagarResponse> cancelar(
            @PathVariable Long id,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        ContaPagarResponse contaCancelada =
                contaPagarService.cancelar(
                        id,
                        usuario.getEmpresa().getId(),
                        usuario
                );

        return ResponseEntity.ok(contaCancelada);
    }


    @GetMapping("/status/{status}")
    public ResponseEntity<List<ContaPagarResponse>> listarPorStatus(
            @PathVariable StatusContaPagar status,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        List<ContaPagarResponse> contas =
                contaPagarService.listarPorStatus(
                        usuario.getEmpresa().getId(),
                        status
                );

        return ResponseEntity.ok(contas);
    }

    @GetMapping("/resumo")
    public ResponseEntity<ResumoContasPagarResponse> obterResumo(
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        ResumoContasPagarResponse resumo =
                contaPagarService.obterResumo(
                        usuario.getEmpresa().getId()
                );

        return ResponseEntity.ok(resumo);
    }


}
