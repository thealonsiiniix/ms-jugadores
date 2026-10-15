package com.example.ms_jugadores.dto;

public record TokenResponse(String token, String tipo, long expiraEnSegundos) {
}
