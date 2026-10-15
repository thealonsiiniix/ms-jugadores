package com.example.ms_jugadores.controller;

import com.example.ms_jugadores.dto.JugadorResponse;
import com.example.ms_jugadores.dto.LoginRequest;
import com.example.ms_jugadores.dto.RegistroRequest;
import com.example.ms_jugadores.dto.TokenResponse;
import com.example.ms_jugadores.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/registro")
    public ResponseEntity<JugadorResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(JugadorResponse.desde(authService.registrar(request)));
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
