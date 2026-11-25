package com.nexora.nexora.dto;

import com.nexora.nexora.model.StatusContaReceber;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class ContaReceberResponse {

    private Long id;
    private Long vendaId;
    private Long clienteId;
    private String cliente;
    private BigDecimal valor;
    private LocalDate vencimento;
    private StatusContaReceber status;
    private LocalDateTime dataPagamento;

    public ContaReceberResponse(
            Long id,
            Long vendaId,
            Long clienteId,
            String cliente,
            BigDecimal valor,
            LocalDate vencimento,
            StatusContaReceber status,
            LocalDateTime dataPagamento
    ) {
        this.id = id;
        this.vendaId = vendaId;
        this.clienteId = clienteId;
        this.cliente = cliente;
        this.valor = valor;
        this.vencimento = vencimento;
        this.status = status;
        this.dataPagamento = dataPagamento;
    }

    public Long getId() {
        return id;
    }

    public Long getVendaId() {
        return vendaId;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public String getCliente() {
        return cliente;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public LocalDate getVencimento() {
        return vencimento;
    }

    public StatusContaReceber getStatus() {
        return status;
    }

    public LocalDateTime getDataPagamento() {
        return dataPagamento;
    }
}