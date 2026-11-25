package com.nexora.nexora.dto;

import java.math.BigDecimal;

public class ClienteDividaResponse {

    private Long clienteId;
    private String cliente;
    private BigDecimal totalDevido;

    public ClienteDividaResponse(
            Long clienteId,
            String cliente,
            BigDecimal totalDevido
    ) {
        this.clienteId = clienteId;
        this.cliente = cliente;
        this.totalDevido = totalDevido;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public String getCliente() {
        return cliente;
    }

    public BigDecimal getTotalDevido() {
        return totalDevido;
    }
}