package com.nexora.nexora;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class GerarSenha implements CommandLineRunner {

    private final PasswordEncoder encoder;

    public GerarSenha(PasswordEncoder encoder) {
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        System.out.println(
                "HASH DA SENHA: " + encoder.encode("123456")
        );
    }
}