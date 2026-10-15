package com.example.ms_jugadores.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Emite y valida tokens JWT firmados con HS256 (RF-06 / RNF-03).
 * Este es el microservicio que EMITE los tokens; los demás solo los validan
 * con la misma clave.
 */
@Service
public class JwtService {

    private final SecretKey key;
    private final long expiracionMs;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration-ms:3600000}") long expiracionMs) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("jwt.secret debe tener al menos 32 caracteres (HS256)");
        }
        this.key = Keys.hmacShaKeyFor(bytes);
        this.expiracionMs = expiracionMs;
    }

    /** El 'sub' del token es el id del jugador. */
    public String generarToken(Long jugadorId, String nombre) {
        long ahora = System.currentTimeMillis();
        return Jwts.builder()
                .subject(String.valueOf(jugadorId))
                .claim("nombre", nombre)
                .issuedAt(new Date(ahora))
                .expiration(new Date(ahora + expiracionMs))
                .signWith(key)
                .compact();
    }

    public long getExpiracionSegundos() {
        return expiracionMs / 1000;
    }

    /** Verifica firma y expiración. Lanza JwtException si el token no es válido. */
    public Claims validar(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        if (claims.getExpiration() == null || claims.getSubject() == null) {
            throw new JwtException("El token debe incluir 'sub' y 'exp'");
        }
        return claims;
    }
}
