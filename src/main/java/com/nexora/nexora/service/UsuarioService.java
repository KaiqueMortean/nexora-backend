package com.nexora.nexora.service;

import com.nexora.nexora.repository.UsuarioRepository;
import com.nexora.nexora.repository.EmpresaRepository;

import com.nexora.nexora.model.Usuario;
import com.nexora.nexora.model.Empresa;
import com.nexora.nexora.model.TipoUsuario;

import com.nexora.nexora.exception.EmailJaCadastradoException;
import com.nexora.nexora.exception.RegraNegocioException;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final EmpresaRepository empresaRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository repository,
            EmpresaRepository empresaRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.repository = repository;
        this.empresaRepository = empresaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario salvar(Usuario usuario) {

        if (usuario == null || usuario.getEmpresa() == null
                || usuario.getEmpresa().getId() == null) {
            throw new RegraNegocioException(
                    "Usuário e empresa são obrigatórios"
            );
        }

        if (repository.existsByEmail(usuario.getEmail())) {
            throw new EmailJaCadastradoException(
                    "E-mail já cadastrado"
            );
        }

        Long empresaId = usuario.getEmpresa().getId();

        Empresa empresa = empresaRepository
                .findById(empresaId)
                .orElseThrow(() -> new RegraNegocioException(
                        "Empresa não encontrada"
                ));

        usuario.setId(null);
        usuario.setEmpresa(empresa);

        usuario.setSenha(
                passwordEncoder.encode(usuario.getSenha())
        );

        return repository.save(usuario);
    }


    public Usuario autenticar(String email, String senha) {

        System.out.println("===== TESTE LOGIN =====");
        System.out.println("Email recebido: " + email);
        System.out.println("Senha recebida: " + senha);

        Usuario usuario = repository
                .findByEmail(email)
                .orElse(null);

        System.out.println("Usuário encontrado: " + (usuario != null));

        if (usuario == null) {
            return null;
        }

        System.out.println("Hash salvo no banco: " + usuario.getSenha());

        boolean senhaConfere = passwordEncoder.matches(
                senha,
                usuario.getSenha()
        );

        System.out.println("Senha confere? " + senhaConfere);

        if (!senhaConfere) {
            return null;
        }

        return usuario;
    }


    public Usuario buscarPorEmail(String email) {
        return repository.findByEmail(email).orElse(null);
    }


    public Usuario salvarNaEmpresa(
            Usuario usuario,
            Empresa empresa
    ) {

        if (usuario == null || empresa == null
                || empresa.getId() == null) {
            throw new RegraNegocioException(
                    "Usuário e empresa são obrigatórios"
            );
        }

        if (repository.existsByEmail(usuario.getEmail())) {
            throw new EmailJaCadastradoException(
                    "E-mail já cadastrado"
            );
        }

        usuario.setId(null);

        usuario.setEmpresa(empresa);

        usuario.setTipo(TipoUsuario.VENDEDOR);

        usuario.setSenha(
                passwordEncoder.encode(usuario.getSenha())
        );

        return repository.save(usuario);
    }
}