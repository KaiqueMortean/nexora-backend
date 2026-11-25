package com.nexora.nexora.dto;

public class ClienteResponse {

    private Long id;
    private String nome;
    private String cpfCnpj;
    private String telefone;
    private String email;

    public ClienteResponse(
            Long id,
            String nome,
            String cpfCnpj,
            String telefone,
            String email
    ) {
        this.id = id;
        this.nome = nome;
        this.cpfCnpj = cpfCnpj;
        this.telefone = telefone;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getCpfCnpj() {
        return cpfCnpj;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getEmail() {
        return email;
    }
}