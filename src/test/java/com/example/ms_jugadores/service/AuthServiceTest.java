package com.example.ms_jugadores.service;

import com.example.ms_jugadores.dto.LoginRequest;
import com.example.ms_jugadores.dto.RegistroRequest;
import com.example.ms_jugadores.dto.TokenResponse;
import com.example.ms_jugadores.model.Jugador;
import com.example.ms_jugadores.repository.JugadorRepository;
import com.example.ms_jugadores.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private static final String SECRET = "una-clave-de-prueba-de-al-menos-32-caracteres!!";

    private final JugadorRepository repo = mock(JugadorRepository.class);
    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private final JwtService jwt = new JwtService(SECRET, 60_000);
    private final AuthService service = new AuthService(repo, encoder, jwt);

    @Test
    void registrarGuardaLaContrasenaCifradaYElCorreoEnMinusculas() {
        when(repo.existsByCorreo("ana@mail.com")).thenReturn(false);
        when(repo.save(any(Jugador.class))).thenAnswer(inv -> inv.getArgument(0));

        Jugador j = service.registrar(new RegistroRequest("Ana", "Ana@Mail.com", "secreto1"));

        assertEquals("ana@mail.com", j.getCorreo());
        assertNotEquals("secreto1", j.getContrasena());
        assertTrue(encoder.matches("secreto1", j.getContrasena()));
    }

    @Test
    void registrarConCorreoRepetidoDa409() {
        when(repo.existsByCorreo("ana@mail.com")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.registrar(new RegistroRequest("Ana", "ana@mail.com", "secreto1")));

        assertEquals(409, ex.getStatusCode().value());
    }

    @Test
    void loginCorrectoDevuelveUnTokenValido() {
        Jugador j = new Jugador(1L, "Ana", "ana@mail.com", encoder.encode("secreto1"));
        when(repo.findByCorreo("ana@mail.com")).thenReturn(Optional.of(j));

        TokenResponse r = service.login(new LoginRequest("ana@mail.com", "secreto1"));

        assertEquals("Bearer", r.tipo());
        assertEquals("1", jwt.validar(r.token()).getSubject());
    }

    @Test
    void loginConContrasenaIncorrectaDa401() {
        Jugador j = new Jugador(1L, "Ana", "ana@mail.com", encoder.encode("secreto1"));
        when(repo.findByCorreo("ana@mail.com")).thenReturn(Optional.of(j));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.login(new LoginRequest("ana@mail.com", "mala")));

        assertEquals(401, ex.getStatusCode().value());
    }

    @Test
    void loginConCorreoInexistenteDa401() {
        when(repo.findByCorreo("nadie@mail.com")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.login(new LoginRequest("nadie@mail.com", "secreto1")));

        assertEquals(401, ex.getStatusCode().value());
    }
}
