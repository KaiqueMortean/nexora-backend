
package com.nexora.nexora.dto;

import java.math.BigDecimal;

public class ProdutoResponse {

    private Long id;
    private String nome;
    private BigDecimal preco;
    private Integer estoque;
    private Boolean ativo;

    // Construtor original para manter compatibilidade
    public ProdutoResponse(
            Long id,
            String nome,
            BigDecimal preco,
            Integer estoque
    ) {
        this(id, nome, preco, estoque, null);
    }

    // Novo construtor com situação do produto
    public ProdutoResponse(
            Long id,
            String nome,
            BigDecimal preco,
            Integer estoque,
            Boolean ativo
    ) {
        this.id = id;
        this.nome = nome;
        this.preco = preco;
        this.estoque = estoque;
        this.ativo = ativo;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public Integer getEstoque() {
        return estoque;
    }

    public Boolean getAtivo() {
        return ativo;
    }
}
