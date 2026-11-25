package com.nexora.nexora.controller;

import com.nexora.nexora.dto.CompraRequest;
import com.nexora.nexora.dto.CompraResponse;
import com.nexora.nexora.dto.ItemCompraRequest;
import com.nexora.nexora.model.*;
import com.nexora.nexora.service.CompraService;
import com.nexora.nexora.service.FornecedorService;
import com.nexora.nexora.service.UsuarioService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import com.nexora.nexora.model.ContaPagar;
import com.nexora.nexora.model.StatusContaPagar;
import com.nexora.nexora.repository.ContaPagarRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/compras")
public class CompraController {


    private final CompraService compraService;
    private final FornecedorService fornecedorService;
    private final UsuarioService usuarioService;
    private final ContaPagarRepository contaPagarRepository;


    public CompraController(
            CompraService compraService,
            FornecedorService fornecedorService,
            UsuarioService usuarioService,
            ContaPagarRepository contaPagarRepository
    ) {

        this.compraService = compraService;
        this.fornecedorService = fornecedorService;
        this.usuarioService = usuarioService;
        this.contaPagarRepository = contaPagarRepository;

    }



    @PostMapping
    public ResponseEntity<CompraResponse> salvar(
            @Valid @RequestBody CompraRequest request,
            Authentication authentication
    ) {


        Usuario usuario =
                usuarioService.buscarPorEmail(
                        authentication.getName()
                );


        if (usuario == null ||
                usuario.getEmpresa() == null) {

            return ResponseEntity.notFound().build();

        }



        Fornecedor fornecedor =
                fornecedorService.buscarPorIdEEmpresa(
                        request.fornecedorId(),
                        usuario.getEmpresa().getId()
                );


        if (fornecedor == null) {

            return ResponseEntity.notFound().build();

        }



        Compra compra = new Compra();

        compra.setFornecedor(fornecedor);



        BigDecimal total = BigDecimal.ZERO;



        Compra salva =
                compraService.salvar(
                        compra,
                        usuario.getEmpresa()
                );



        for (ItemCompraRequest itemRequest :
                request.itens()) {


            ItemCompra item = new ItemCompra();


            Produto produto = new Produto();

            produto.setId(
                    itemRequest.produtoId()
            );


            item.setCompra(salva);

            item.setProduto(produto);

            item.setQuantidade(
                    itemRequest.quantidade()
            );

            item.setValorUnitario(
                    itemRequest.valorUnitario()
            );


            total = total.add(
                    itemRequest.valorUnitario()
                            .multiply(
                                    BigDecimal.valueOf(
                                            itemRequest.quantidade()
                                    )
                            )
            );


            compraService.adicionarItem(item);

        }


        salva.setValorTotal(total);


        compraService.salvar(
                salva,
                usuario.getEmpresa()
        );

        ContaPagar conta = new ContaPagar();

        conta.setDescricao(
                "Compra - " + fornecedor.getNome()
        );

        conta.setValor(total);

        conta.setDataCadastro(
                LocalDateTime.now()
        );

        conta.setDataVencimento(
                LocalDate.now().plusDays(30)
        );

        conta.setStatus(
                StatusContaPagar.PENDENTE
        );

        conta.setCategoria(
                "COMPRA"
        );

        conta.setFornecedor(
                fornecedor.getNome()
        );

        conta.setEmpresa(
                usuario.getEmpresa()
        );

        conta.setUsuario(
                usuario
        );

        contaPagarRepository.save(conta);



        return ResponseEntity.ok(
                toResponse(salva)
        );

    }



    @GetMapping
    public ResponseEntity<List<CompraResponse>> listar(
            Authentication authentication
    ) {


        Usuario usuario =
                usuarioService.buscarPorEmail(
                        authentication.getName()
                );


        List<CompraResponse> compras =
                compraService
                        .listarPorEmpresa(
                                usuario.getEmpresa().getId()
                        )
                        .stream()
                        .map(this::toResponse)
                        .toList();


        return ResponseEntity.ok(compras);

    }



    private CompraResponse toResponse(
            Compra compra
    ) {


        return new CompraResponse(

                compra.getId(),

                compra.getFornecedor()
                        .getNome(),

                compra.getData(),

                compra.getValorTotal()

        );

    }

}