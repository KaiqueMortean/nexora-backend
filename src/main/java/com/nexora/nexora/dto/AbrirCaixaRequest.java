package com.nexora.nexora.dto;

import java.math.BigDecimal;

public class AbrirCaixaRequest {

    private BigDecimal saldoInicial;

    public BigDecimal getSaldoInicial() {
        return saldoInicial;
    }

    public void setSaldoInicial(BigDecimal saldoInicial) {
        this.saldoInicial = saldoInicial;
    }
}