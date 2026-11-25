
package com.nexora.nexora.controller;

import com.nexora.nexora.dto.ClienteDividaResponse;
import com.nexora.nexora.dto.ContaReceberResponse;
import com.nexora.nexora.dto.ResumoFinanceiroResponse;
import com.nexora.nexora.model.ContaReceber;
import com.nexora.nexora.model.StatusContaReceber;
import com.nexora.nexora.model.Usuario;
import com.nexora.nexora.service.ContaReceberService;
import com.nexora.nexora.service.UsuarioService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/contas-receber")
public class ContaReceberController {

    private final ContaReceberService contaService;
    private final UsuarioService usuarioService;

    public ContaReceberController(
            ContaReceberService contaService,
            UsuarioService usuarioService
    ) {
        this.contaService = contaService;
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public ResponseEntity<List<ContaReceberResponse>> listar(
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        List<ContaReceberResponse> contas = contaService
                .listarPorEmpresa(usuario.getEmpresa().getId())
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(contas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContaReceberResponse> buscar(
            @PathVariable Long id,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        ContaReceber conta = contaService.buscarPorIdEEmpresa(
                id,
                usuario.getEmpresa().getId()
        );

        if (conta == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(toResponse(conta));
    }

    @PutMapping("/{id}/pagar")
    public ResponseEntity<ContaReceberResponse> pagar(
            @PathVariable Long id,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        ContaReceber conta = contaService.pagar(
                id,
                usuario.getEmpresa().getId(),
                usuario
        );

        return ResponseEntity.ok(toResponse(conta));
    }

    @GetMapping("/resumo")
    public ResponseEntity<ResumoFinanceiroResponse> resumo(
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        ResumoFinanceiroResponse resumo =
                contaService.gerarResumo(
                        usuario.getEmpresa().getId()
                );

        return ResponseEntity.ok(resumo);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<ContaReceberResponse>> listarPorStatus(
            @PathVariable StatusContaReceber status,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        List<ContaReceberResponse> contas = contaService
                .listarPorStatus(
                        usuario.getEmpresa().getId(),
                        status
                )
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(contas);
    }

    @GetMapping("/cliente/{clienteId}/divida")
    public ResponseEntity<ClienteDividaResponse> dividaCliente(
            @PathVariable Long clienteId,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        ClienteDividaResponse divida =
                contaService.calcularDividaCliente(
                        usuario.getEmpresa().getId(),
                        clienteId
                );

        if (divida == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(divida);
    }

    private ContaReceberResponse toResponse(ContaReceber conta) {

        return new ContaReceberResponse(
                conta.getId(),
                conta.getVenda().getId(),
                conta.getCliente().getId(),
                conta.getCliente().getNome(),
                conta.getValor(),
                conta.getVencimento(),
                conta.getStatus(),
                conta.getDataPagamento()
        );
    }
}
