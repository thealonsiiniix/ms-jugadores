package com.example.ms_jugadores.controller;

import com.example.ms_jugadores.dto.ActualizarJugadorRequest;
import com.example.ms_jugadores.dto.JugadorResponse;
import com.example.ms_jugadores.service.JugadorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Consulta y administración de jugadores (protegido con JWT).
 * El registro de nuevos jugadores se hace en POST /api/v1/auth/registro.
 */
@RestController
@RequestMapping("/api/v1/jugadores")
public class JugadorController {

    private final JugadorService jugadorService;

    public JugadorController(JugadorService jugadorService) {
        this.jugadorService = jugadorService;
    }

    @GetMapping
    public ResponseEntity<List<JugadorResponse>> listarJugadores() {
        return ResponseEntity.ok(
                jugadorService.listarJugadores().stream().map(JugadorResponse::desde).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<JugadorResponse> buscarJugador(@PathVariable Long id) {
        return jugadorService.buscarPorId(id)
                .map(JugadorResponse::desde)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<JugadorResponse> actualizarJugador(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarJugadorRequest request) {

        return jugadorService.actualizarJugador(id, request)
                .map(JugadorResponse::desde)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarJugador(@PathVariable Long id) {
        if (jugadorService.eliminarJugador(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    @GetMapping("/hola_mundo")
    public String hola_mundo(){
        return "hola_mundo";
    }
}
