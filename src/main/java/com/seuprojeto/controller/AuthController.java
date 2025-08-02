package com.seuprojeto.controller;

import com.seuprojeto.dto.LoginRequestDTO;
import com.seuprojeto.dto.LoginResponseDTO;
import com.seuprojeto.security.JwtService;
import com.seuprojeto.service.UserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserDetailsServiceImpl userDetailsService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO loginRequest) {
        System.out.println("=== INICIANDO LOGIN ===");
        System.out.println("Email recebido: " + loginRequest.getEmail());
        System.out.println("Senha recebida: " + (loginRequest.getSenha() != null ? "***" : "null"));

        try {
            // Tenta autenticar o usuário usando AuthenticationManager
            System.out.println("Tentando autenticar...");
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getSenha()
                    )
            );

            System.out.println("Autenticação bem-sucedida!");

            // Se autenticado, carregamos os detalhes do usuário
            UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.getEmail());
            System.out.println("UserDetails carregado: " + userDetails.getUsername());

            // Geramos o token JWT para o usuário
            String token = jwtService.gerarToken(userDetails.getUsername());
            System.out.println("Token gerado com sucesso");

            // Retorna o token na resposta
            return ResponseEntity.ok(new LoginResponseDTO(token));

        } catch (AuthenticationException e) {
            // Log do erro para debug
            System.err.println("=== ERRO DE AUTENTICAÇÃO ===");
            System.err.println("Tipo: " + e.getClass().getSimpleName());
            System.err.println("Mensagem: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(401).body("Credenciais inválidas: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("=== ERRO GERAL ===");
            System.err.println("Tipo: " + e.getClass().getSimpleName());
            System.err.println("Mensagem: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro interno: " + e.getMessage());
        }
    }
}