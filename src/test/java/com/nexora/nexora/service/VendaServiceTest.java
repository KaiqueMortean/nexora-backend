
package com.nexora.nexora.service;

import com.nexora.nexora.dto.ItemVendaRequest;
import com.nexora.nexora.dto.VendaRequest;
import com.nexora.nexora.model.*;
import com.nexora.nexora.repository.VendaRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class VendaServiceTest {

    @Test
    void deveRejeitarVendaSemChaveIdempotencia() {

        VendaService service = new VendaService(
                null, null, null,
                null, null, null,
                null, null, null
        );

        Empresa empresa = new Empresa();
        empresa.setId(1L);

        Usuario usuario = new Usuario();
        usuario.setEmpresa(empresa);

        VendaRequest request = new VendaRequest();
        request.setFormaPagamento(FormaPagamento.PIX);

        RuntimeException erro = assertThrows(
                RuntimeException.class,
                () -> service.criar(request, empresa, usuario)
        );

        assertTrue(
                erro.getMessage().contains(
                        "chave de idempotência é obrigatória"
                )
        );
    }

    @Test
    void deveRetornarVendaExistenteSemDuplicar() {

        VendaRepository vendaRepository =
                mock(VendaRepository.class);

        EntityManager entityManager =
                mock(EntityManager.class);

        Empresa empresa = criarEmpresa();
        Usuario usuario = criarUsuario(empresa);

        Venda vendaExistente = criarVendaExistente(
                empresa,
                1
        );

        VendaRequest request = criarRequest(1);

        configurarMocks(
                vendaRepository,
                entityManager,
                empresa,
                vendaExistente
        );

        VendaService service = criarService(
                vendaRepository,
                entityManager
        );

        Venda resultado = service.criar(
                request,
                empresa,
                usuario
        );

        assertNotNull(resultado);
        assertEquals(15L, resultado.getId());

        verify(vendaRepository, never())
                .save(any(Venda.class));

        verify(vendaRepository, times(1))
                .findByEmpresaIdAndChaveIdempotencia(
                        1L,
                        "TESTE-001"
                );
    }

    @Test
    void deveRejeitarMesmaChaveComQuantidadeDiferente() {

        VendaRepository vendaRepository =
                mock(VendaRepository.class);

        EntityManager entityManager =
                mock(EntityManager.class);

        Empresa empresa = criarEmpresa();
        Usuario usuario = criarUsuario(empresa);

        // Venda original: 1 unidade.
        Venda vendaExistente = criarVendaExistente(
                empresa,
                1
        );

        // Nova tentativa: 2 unidades com a mesma chave.
        VendaRequest request = criarRequest(2);

        configurarMocks(
                vendaRepository,
                entityManager,
                empresa,
                vendaExistente
        );

        VendaService service = criarService(
                vendaRepository,
                entityManager
        );

        RuntimeException erro = assertThrows(
                RuntimeException.class,
                () -> service.criar(
                        request,
                        empresa,
                        usuario
                )
        );

        assertTrue(
                erro.getMessage().contains(
                        "chave de idempotência já foi utilizada"
                )
        );

        // Não pode criar outra venda.
        verify(vendaRepository, never())
                .save(any(Venda.class));
    }

    private Empresa criarEmpresa() {
        Empresa empresa = new Empresa();
        empresa.setId(1L);
        return empresa;
    }

    private Usuario criarUsuario(Empresa empresa) {
        Usuario usuario = new Usuario();
        usuario.setEmpresa(empresa);
        return usuario;
    }

    private Venda criarVendaExistente(
            Empresa empresa,
            int quantidade
    ) {

        Produto produto = new Produto();

        ReflectionTestUtils.setField(
                produto,
                "id",
                4L
        );

        ItemVenda item = new ItemVenda();
        item.setProduto(produto);
        item.setQuantidade(quantidade);

        Venda venda = new Venda();

        ReflectionTestUtils.setField(
                venda,
                "id",
                15L
        );

        venda.setEmpresa(empresa);
        venda.setFormaPagamento(FormaPagamento.PIX);
        venda.setChaveIdempotencia("TESTE-001");
        venda.setItens(List.of(item));

        ContaBancaria conta = new ContaBancaria();

        ReflectionTestUtils.setField(
                conta,
                "id",
                1L
        );

        venda.setContaBancaria(conta);

        return venda;
    }

    private VendaRequest criarRequest(int quantidade) {

        ItemVendaRequest item = new ItemVendaRequest();
        item.setProdutoId(4L);
        item.setQuantidade(quantidade);

        VendaRequest request = new VendaRequest();

        request.setFormaPagamento(FormaPagamento.PIX);
        request.setContaBancariaId(1L);
        request.setChaveIdempotencia("TESTE-001");
        request.setItens(List.of(item));

        return request;
    }

    private void configurarMocks(
            VendaRepository vendaRepository,
            EntityManager entityManager,
            Empresa empresa,
            Venda vendaExistente
    ) {

        when(
                entityManager.find(
                        eq(Empresa.class),
                        eq(1L),
                        eq(LockModeType.PESSIMISTIC_WRITE)
                )
        ).thenReturn(empresa);

        when(
                vendaRepository.findByEmpresaIdAndChaveIdempotencia(
                        1L,
                        "TESTE-001"
                )
        ).thenReturn(Optional.of(vendaExistente));
    }

    private VendaService criarService(
            VendaRepository vendaRepository,
            EntityManager entityManager
    ) {

        return new VendaService(
                vendaRepository,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                entityManager
        );
    }
}
