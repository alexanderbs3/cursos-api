package com.seuprojeto.service;

import com.seuprojeto.model.Usuario;
import com.seuprojeto.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder; // Adicionar esta dependência

    // Listar todos os usuários
    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    // Buscar usuário por email
    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    // Salvar ou atualizar usuário com senha criptografada
    public Usuario salvar(Usuario usuario) {
        // Se é um novo usuário ou a senha foi alterada, criptografa
        if (usuario.getId() == null || isPasswordChanged(usuario)) {
            usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
        }
        return usuarioRepository.save(usuario);
    }

    // Método auxiliar para verificar se a senha foi alterada
    private boolean isPasswordChanged(Usuario usuario) {
        if (usuario.getId() == null) {
            return true; // Novo usuário
        }

        Optional<Usuario> usuarioExistente = usuarioRepository.findById(usuario.getId());
        if (usuarioExistente.isPresent()) {
            // Se a senha atual não bate com a criptografada no banco, foi alterada
            return !passwordEncoder.matches(usuario.getSenha(), usuarioExistente.get().getSenha());
        }

        return true;
    }

    // Deletar usuário por id
    public void deletar(Long id) {
        usuarioRepository.deleteById(id);
    }

    // Buscar usuário por id
    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioRepository.findById(id);
    }
}