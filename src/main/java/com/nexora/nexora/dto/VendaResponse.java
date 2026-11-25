package com.nexora.nexora.dto;

import com.nexora.nexora.model.FormaPagamento;
import com.nexora.nexora.model.StatusVenda;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class VendaResponse {

    private Long id;
    private LocalDateTime data;
    private BigDecimal total;
    private FormaPagamento formaPagamento;
    private StatusVenda status;
    private Long clienteId;
    private String cliente;
    private List<ItemVendaResponse> itens;

    public VendaResponse(
            Long id,
            LocalDateTime data,
            BigDecimal total,
            FormaPagamento formaPagamento,
            StatusVenda status,
            Long clienteId,
            String cliente,
            List<ItemVendaResponse> itens
    ) {
        this.id = id;
        this.data = data;
        this.total = total;
        this.formaPagamento = formaPagamento;
        this.status = status;
        this.clienteId = clienteId;
        this.cliente = cliente;
        this.itens = itens;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getData() {
        return data;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public String getCliente() {
        return cliente;
    }

    public List<ItemVendaResponse> getItens() {
        return itens;
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public StatusVenda getStatus() {
        return status;
    }
}