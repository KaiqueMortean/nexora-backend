package com.nexora.nexora.dto;

import com.nexora.nexora.model.TipoMovimentacaoCaixa;

import java.math.BigDecimal;

public class MovimentacaoCaixaRequest {

    private BigDecimal valor;
    private TipoMovimentacaoCaixa tipo;
    private String descricao;

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public TipoMovimentacaoCaixa getTipo() {
        return tipo;
    }

    public void setTipo(TipoMovimentacaoCaixa tipo) {
        this.tipo = tipo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
}