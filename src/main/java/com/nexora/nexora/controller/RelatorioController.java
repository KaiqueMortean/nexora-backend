
package com.nexora.nexora.controller;

import com.nexora.nexora.dto.RelatorioVendasResponse;
import com.nexora.nexora.model.Usuario;
import com.nexora.nexora.service.RelatorioService;
import com.nexora.nexora.service.UsuarioService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import com.nexora.nexora.dto.ProdutoMaisVendidoResponse;
import java.util.List;
import com.nexora.nexora.dto.FaturamentoDiarioResponse;

@RestController
@RequestMapping("/relatorios")
public class RelatorioController {

    private final RelatorioService relatorioService;
    private final UsuarioService usuarioService;

    public RelatorioController(
            RelatorioService relatorioService,
            UsuarioService usuarioService
    ) {
        this.relatorioService = relatorioService;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/vendas")
    public ResponseEntity<RelatorioVendasResponse> relatorioVendas(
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

        RelatorioVendasResponse relatorio =
                relatorioService.gerarRelatorioVendas(
                        usuario.getEmpresa().getId(),
                        inicio,
                        fim
                );

        return ResponseEntity.ok(relatorio);
    }


    @GetMapping("/produtos-mais-vendidos")
    public ResponseEntity<List<ProdutoMaisVendidoResponse>> produtosMaisVendidos(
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

        List<ProdutoMaisVendidoResponse> relatorio =
                relatorioService.gerarRelatorioProdutosMaisVendidos(
                        usuario.getEmpresa().getId(),
                        inicio,
                        fim
                );

        return ResponseEntity.ok(relatorio);
    }

    @GetMapping("/faturamento-diario")
    public ResponseEntity<List<FaturamentoDiarioResponse>> faturamentoDiario(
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

        List<FaturamentoDiarioResponse> relatorio =
                relatorioService.gerarFaturamentoDiario(
                        usuario.getEmpresa().getId(),
                        inicio,
                        fim
                );

        return ResponseEntity.ok(relatorio);
    }


}
