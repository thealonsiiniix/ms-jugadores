package com.example.ms_jugadores.service;



import com.example.ms_jugadores.model.Jugador;
import com.example.ms_jugadores.repository.JugadorRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class JugadorService {

    private final JugadorRepository jugadorRepository;

    public JugadorService(JugadorRepository jugadorRepository) {
        this.jugadorRepository = jugadorRepository;
    }

    public List<Jugador> listarJugadores() {
        return jugadorRepository.findAll();
    }

    public Optional<Jugador> buscarPorId(Long id) {
        return jugadorRepository.findById(id);
    }

    public Jugador guardarJugador(Jugador jugador) {
        return jugadorRepository.save(jugador);
    }

    public Optional<Jugador> actualizarJugador(Long id, Jugador datosJugador) {

        return jugadorRepository.findById(id).map(jugador -> {

            jugador.setNombre(datosJugador.getNombre());
            jugador.setCorreo(datosJugador.getCorreo());

            return jugadorRepository.save(jugador);
        });
    }

    public boolean eliminarJugador(Long id) {

        if (jugadorRepository.existsById(id)) {
            jugadorRepository.deleteById(id);
            return true;
        }

        return false;
    }
}
