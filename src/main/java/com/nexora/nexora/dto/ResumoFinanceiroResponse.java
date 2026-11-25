package com.nexora.nexora.dto;

import java.math.BigDecimal;

public class ResumoFinanceiroResponse {

    private BigDecimal totalPendente;
    private BigDecimal totalVencido;
    private BigDecimal totalRecebido;

    public ResumoFinanceiroResponse(
            BigDecimal totalPendente,
            BigDecimal totalVencido,
            BigDecimal totalRecebido
    ) {
        this.totalPendente = totalPendente;
        this.totalVencido = totalVencido;
        this.totalRecebido = totalRecebido;
    }

    public BigDecimal getTotalPendente() {
        return totalPendente;
    }

    public BigDecimal getTotalVencido() {
        return totalVencido;
    }

    public BigDecimal getTotalRecebido() {
        return totalRecebido;
    }
}