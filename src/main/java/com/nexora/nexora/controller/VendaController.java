package com.nexora.nexora.controller;

import com.nexora.nexora.dto.ItemVendaResponse;
import com.nexora.nexora.dto.VendaRequest;
import com.nexora.nexora.dto.VendaResponse;
import com.nexora.nexora.model.Usuario;
import com.nexora.nexora.model.Venda;
import com.nexora.nexora.service.UsuarioService;
import com.nexora.nexora.service.VendaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/vendas")
public class VendaController {

    private final VendaService vendaService;
    private final UsuarioService usuarioService;

    public VendaController(
            VendaService vendaService,
            UsuarioService usuarioService
    ) {
        this.vendaService = vendaService;
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<VendaResponse> criar(
            @Valid @RequestBody VendaRequest request,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        Venda venda = vendaService.criar(
                request,
                usuario.getEmpresa(),
                usuario
        );

        return ResponseEntity
                .status(201)
                .body(toResponse(venda));
    }

    @GetMapping
    public ResponseEntity<List<VendaResponse>> listar(
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        List<VendaResponse> vendas = vendaService
                .listarPorEmpresa(usuario.getEmpresa().getId())
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(vendas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VendaResponse> buscarPorId(
            @PathVariable Long id,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        Venda venda = vendaService.buscarPorIdEEmpresa(
                id,
                usuario.getEmpresa().getId()
        );

        if (venda == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(toResponse(venda));
    }

    @PostMapping("/{id}/cancelar")
    public ResponseEntity<VendaResponse> cancelar(
            @PathVariable Long id,
            Authentication authentication
    ) {

        System.out.println("ENTROU NO CANCELAMENTO DA VENDA: " + id);

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        Venda vendaCancelada = vendaService.cancelar(id, usuario.getEmpresa().getId(), usuario);

        return ResponseEntity.ok(
                toResponse(vendaCancelada)
        );
    }

    private VendaResponse toResponse(Venda venda) {

        List<ItemVendaResponse> itens = venda.getItens()
                .stream()
                .map(item -> new ItemVendaResponse(
                        item.getProduto().getId(),
                        item.getNomeProduto(),
                        item.getQuantidade(),
                        item.getPrecoUnitario(),
                        item.getSubtotal()
                ))
                .toList();

        Long clienteId = null;
        String clienteNome = null;

        if (venda.getCliente() != null) {
            clienteId = venda.getCliente().getId();
            clienteNome = venda.getCliente().getNome();
        }

        return new VendaResponse(
                venda.getId(),
                venda.getData(),
                venda.getTotal(),
                venda.getFormaPagamento(),
                venda.getStatus(),
                clienteId,
                clienteNome,
                itens
        );

    }
}