package com.example.ms_jugadores.service;

import com.example.ms_jugadores.dto.LoginRequest;
import com.example.ms_jugadores.dto.RegistroRequest;
import com.example.ms_jugadores.dto.TokenResponse;
import com.example.ms_jugadores.model.Jugador;
import com.example.ms_jugadores.repository.JugadorRepository;
import com.example.ms_jugadores.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final JugadorRepository jugadorRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(JugadorRepository jugadorRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.jugadorRepository = jugadorRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public Jugador registrar(RegistroRequest request) {
        String correo = normalizar(request.correo());

        if (jugadorRepository.existsByCorreo(correo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }

        Jugador jugador = new Jugador();
        jugador.setNombre(request.nombre().trim());
        jugador.setCorreo(correo);
        jugador.setContrasena(passwordEncoder.encode(request.contrasena()));

        return jugadorRepository.save(jugador);
    }

    public TokenResponse login(LoginRequest request) {
        Jugador jugador = jugadorRepository.findByCorreo(normalizar(request.correo()))
                .filter(j -> passwordEncoder.matches(request.contrasena(), j.getContrasena()))
                // Mismo mensaje si falla el correo o la contraseña, para no revelar cuál fue
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas"));

        String token = jwtService.generarToken(jugador.getId(), jugador.getNombre());
        return new TokenResponse(token, "Bearer", jwtService.getExpiracionSegundos());
    }

    private String normalizar(String correo) {
        return correo.trim().toLowerCase();
    }
}
