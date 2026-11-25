
package com.nexora.nexora.controller;

import com.nexora.nexora.dto.TransferenciaBancariaRequest;
import com.nexora.nexora.dto.TransferenciaBancariaResponse;
import com.nexora.nexora.model.Usuario;
import com.nexora.nexora.service.TransferenciaBancariaService;
import com.nexora.nexora.service.UsuarioService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transferencias-bancarias")
public class TransferenciaBancariaController {

    private final TransferenciaBancariaService transferenciaService;
    private final UsuarioService usuarioService;

    public TransferenciaBancariaController(
            TransferenciaBancariaService transferenciaService,
            UsuarioService usuarioService
    ) {
        this.transferenciaService = transferenciaService;
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<TransferenciaBancariaResponse> transferir(
            @Valid @RequestBody TransferenciaBancariaRequest request,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        TransferenciaBancariaResponse resposta =
                transferenciaService.transferir(request, usuario);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(resposta);
    }
}
