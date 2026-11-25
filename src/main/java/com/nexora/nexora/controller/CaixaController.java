
package com.nexora.nexora.controller;

import com.nexora.nexora.dto.AbrirCaixaRequest;
import com.nexora.nexora.dto.CaixaResponse;
import com.nexora.nexora.dto.MovimentacaoCaixaRequest;
import com.nexora.nexora.dto.MovimentacaoCaixaResponse;

import com.nexora.nexora.model.Caixa;
import com.nexora.nexora.model.MovimentacaoCaixa;
import com.nexora.nexora.model.Usuario;

import com.nexora.nexora.service.CaixaService;
import com.nexora.nexora.service.MovimentacaoCaixaService;
import com.nexora.nexora.service.UsuarioService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/caixas")
public class CaixaController {

    private final CaixaService caixaService;
    private final UsuarioService usuarioService;
    private final MovimentacaoCaixaService movimentacaoCaixaService;

    public CaixaController(
            CaixaService caixaService,
            UsuarioService usuarioService,
            MovimentacaoCaixaService movimentacaoCaixaService
    ) {
        this.caixaService = caixaService;
        this.usuarioService = usuarioService;
        this.movimentacaoCaixaService = movimentacaoCaixaService;
    }

    @PostMapping("/abrir")
    public ResponseEntity<CaixaResponse> abrir(
            @RequestBody AbrirCaixaRequest request,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        Caixa caixa = caixaService.abrir(
                request.getSaldoInicial(),
                usuario.getEmpresa(),
                usuario
        );

        return ResponseEntity
                .status(201)
                .body(toCaixaResponse(caixa));
    }

    @GetMapping("/aberto")
    public ResponseEntity<CaixaResponse> buscarAberto(
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        Caixa caixa = caixaService.buscarAberto(
                usuario.getEmpresa().getId()
        );

        if (caixa == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(toCaixaResponse(caixa));
    }

    // LISTAR TODOS OS CAIXAS DA EMPRESA

    @GetMapping
    public ResponseEntity<List<CaixaResponse>> listarCaixas(
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        List<CaixaResponse> caixas = caixaService
                .listarPorEmpresa(usuario.getEmpresa().getId())
                .stream()
                .map(this::toCaixaResponse)
                .toList();

        return ResponseEntity.ok(caixas);
    }

    // HISTORICO DO CAIXA ABERTO

    @GetMapping("/movimentacoes")
    public ResponseEntity<List<MovimentacaoCaixaResponse>> listarMovimentacoes(
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        Caixa caixa = caixaService.buscarAberto(
                usuario.getEmpresa().getId()
        );

        if (caixa == null) {
            return ResponseEntity.notFound().build();
        }

        List<MovimentacaoCaixaResponse> movimentacoes =
                movimentacaoCaixaService.listar(caixa.getId())
                        .stream()
                        .map(this::toMovimentacaoResponse)
                        .toList();

        return ResponseEntity.ok(movimentacoes);
    }

    // HISTORICO DE UM CAIXA ESPECIFICO

    @GetMapping("/{id}/movimentacoes")
    public ResponseEntity<List<MovimentacaoCaixaResponse>> listarMovimentacoesPorCaixa(
            @PathVariable Long id,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        Caixa caixa = caixaService.buscarPorIdEEmpresa(
                id,
                usuario.getEmpresa().getId()
        );

        if (caixa == null) {
            return ResponseEntity.notFound().build();
        }

        List<MovimentacaoCaixaResponse> movimentacoes =
                movimentacaoCaixaService.listar(caixa.getId())
                        .stream()
                        .map(this::toMovimentacaoResponse)
                        .toList();

        return ResponseEntity.ok(movimentacoes);
    }

    // REGISTRAR MOVIMENTACAO MANUAL

    @PostMapping("/movimentacoes")
    public ResponseEntity<MovimentacaoCaixaResponse> registrarMovimentacao(
            @RequestBody MovimentacaoCaixaRequest request,
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        MovimentacaoCaixa movimentacao =
                movimentacaoCaixaService.registrar(
                        request.getValor(),
                        request.getTipo(),
                        request.getDescricao(),
                        usuario.getEmpresa(),
                        usuario
                );

        return ResponseEntity
                .status(201)
                .body(toMovimentacaoResponse(movimentacao));
    }

    // CONSULTAR SALDO DO CAIXA ABERTO

    @GetMapping("/saldo")
    public ResponseEntity<BigDecimal> consultarSaldo(
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        Caixa caixa = caixaService.buscarAberto(
                usuario.getEmpresa().getId()
        );

        if (caixa == null) {
            return ResponseEntity.notFound().build();
        }

        BigDecimal saldo =
                movimentacaoCaixaService.calcularSaldo(caixa);

        return ResponseEntity.ok(saldo);
    }

    // FECHAR CAIXA

    @PostMapping("/fechar")
    public ResponseEntity<CaixaResponse> fechar(
            Authentication authentication
    ) {

        Usuario usuario = usuarioService.buscarPorEmail(
                authentication.getName()
        );

        if (usuario == null || usuario.getEmpresa() == null) {
            return ResponseEntity.notFound().build();
        }

        Caixa caixa = caixaService.fechar(
                usuario.getEmpresa()
        );

        return ResponseEntity.ok(toCaixaResponse(caixa));
    }

    // CONVERTER CAIXA PARA DTO

    private CaixaResponse toCaixaResponse(Caixa caixa) {

        return new CaixaResponse(
                caixa.getId(),
                caixa.getDataAbertura(),
                caixa.getDataFechamento(),
                caixa.getSaldoInicial(),
                caixa.getSaldoFinal(),
                caixa.getStatus(),
                caixa.getEmpresa().getId(),
                caixa.getUsuario().getId()
        );
    }

    // CONVERTER MOVIMENTACAO PARA DTO

    private MovimentacaoCaixaResponse toMovimentacaoResponse(
            MovimentacaoCaixa movimentacao
    ) {

        return new MovimentacaoCaixaResponse(
                movimentacao.getId(),
                movimentacao.getData(),
                movimentacao.getValor(),
                movimentacao.getTipo(),
                movimentacao.getDescricao(),
                movimentacao.getCaixa().getId(),
                movimentacao.getUsuario().getId()
        );
    }
}
