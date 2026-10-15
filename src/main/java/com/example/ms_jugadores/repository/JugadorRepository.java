package com.example.ms_jugadores.repository;

import com.example.ms_jugadores.model.Jugador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JugadorRepository extends JpaRepository<Jugador, Long> {

    Optional<Jugador> findByCorreo(String correo);

    boolean existsByCorreo(String correo);
}
