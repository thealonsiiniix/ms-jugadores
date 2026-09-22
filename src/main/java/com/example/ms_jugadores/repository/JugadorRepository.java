package com.example.ms_jugadores.repository;

import com.example.ms_jugadores.model.Jugador;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JugadorRepository extends JpaRepository<Jugador, Long> {
}