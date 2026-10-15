package com.example.ms_jugadores.dto;

import com.example.ms_jugadores.model.Jugador;

public record JugadorResponse(Long id, String nombre, String correo) {

    public static JugadorResponse desde(Jugador jugador) {
        return new JugadorResponse(jugador.getId(), jugador.getNombre(), jugador.getCorreo());
    }
}
