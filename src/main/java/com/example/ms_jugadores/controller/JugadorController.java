package com.example.ms_jugadores.controller;


import com.example.ms_jugadores.model.Jugador;
import com.example.ms_jugadores.service.JugadorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/jugadores")
public class JugadorController {

    private final JugadorService jugadorService;

    public JugadorController(JugadorService jugadorService) {
        this.jugadorService = jugadorService;
    }

    @GetMapping
    public ResponseEntity<List<Jugador>> listarJugadores() {

        return ResponseEntity.ok(jugadorService.listarJugadores());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Jugador> buscarJugador(@PathVariable Long id) {

        return jugadorService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Jugador> crearJugador(
            @Valid @RequestBody Jugador jugador) {

        Jugador nuevoJugador = jugadorService.guardarJugador(jugador);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(nuevoJugador);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Jugador> actualizarJugador(
            @PathVariable Long id,
            @Valid @RequestBody Jugador jugador) {

        return jugadorService.actualizarJugador(id, jugador)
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
}
