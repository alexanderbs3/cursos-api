package com.seuprojeto.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.function.Function;

@Service
public class JwtService {

    @Value("${security.jwt.expiracao}")
    private long expiracao;

    @Value("${security.jwt.chave-assinatura}")
    private String chaveAssinatura;

    // Cria uma chave segura a partir da string
    private SecretKey getSigningKey() {
        // Garante que a chave tenha pelo menos 256 bits (32 bytes) para HS256
        byte[] keyBytes = chaveAssinatura.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            // Se a chave for muito pequena, adiciona padding
            byte[] paddedKey = new byte[32];
            System.arraycopy(keyBytes, 0, paddedKey, 0, Math.min(keyBytes.length, 32));
            return Keys.hmacShaKeyFor(paddedKey);
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // Gera o token JWT com base no e-mail do usuário
    public String gerarToken(String email) {
        System.out.println("Gerando token para: " + email);
        try {
            String token = Jwts.builder()
                    .setSubject(email)
                    .setIssuedAt(new Date(System.currentTimeMillis()))
                    .setExpiration(new Date(System.currentTimeMillis() + expiracao))
                    .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                    .compact();
            System.out.println("Token gerado com sucesso");
            return token;
        } catch (Exception e) {
            System.err.println("Erro ao gerar token: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    // Extrai o e-mail (subject) do token
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // Verifica se o token está válido (não expirado e com assinatura correta)
    public boolean isTokenValid(String token, org.springframework.security.core.userdetails.UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    // Verifica se o token está expirado
    private boolean isTokenExpired(String token) {
        Date expiration = extractClaim(token, Claims::getExpiration);
        return expiration.before(new Date());
    }

    // Extrai qualquer informação do token (via Claims)
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    // Recupera todos os claims do token
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}