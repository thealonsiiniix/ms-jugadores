package com.example.ms_jugadores.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    private static final String SECRET = "una-clave-de-prueba-de-al-menos-32-caracteres!!";
    private static final String OTRA = "otra-clave-distinta-de-al-menos-32-caracteres!!!";

    private final JwtService service = new JwtService(SECRET, 60_000);

    @Test
    void tokenGeneradoSeValidaYTraeElIdDelJugador() {
        String token = service.generarToken(7L, "Ana");
        assertEquals("7", service.validar(token).getSubject());
    }

    @Test
    void tokenExpiradoSeRechaza() {
        JwtService expirado = new JwtService(SECRET, -60_000);
        String token = expirado.generarToken(7L, "Ana");
        assertThrows(JwtException.class, () -> service.validar(token));
    }

    @Test
    void tokenFirmadoConOtraClaveSeRechaza() {
        String token = new JwtService(OTRA, 60_000).generarToken(7L, "Ana");
        assertThrows(JwtException.class, () -> service.validar(token));
    }

    @Test
    void tokenSinExpiracionSeRechaza() {
        String sinExp = Jwts.builder()
                .subject("7")
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)))
                .compact();
        assertThrows(JwtException.class, () -> service.validar(sinExp));
    }

    @Test
    void secretoCortoNoSePermite() {
        assertThrows(IllegalStateException.class, () -> new JwtService("corto", 60_000));
    }
}
