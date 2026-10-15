package com.example.ms_jugadores.service;

import com.example.ms_jugadores.dto.ActualizarJugadorRequest;
import com.example.ms_jugadores.model.Jugador;
import com.example.ms_jugadores.repository.JugadorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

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

    public Optional<Jugador> actualizarJugador(Long id, ActualizarJugadorRequest datos) {
        String correo = datos.correo().trim().toLowerCase();

        return jugadorRepository.findById(id).map(jugador -> {
            boolean correoDeOtro = jugadorRepository.findByCorreo(correo)
                    .filter(otro -> !otro.getId().equals(id))
                    .isPresent();
            if (correoDeOtro) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
            }
            jugador.setNombre(datos.nombre().trim());
            jugador.setCorreo(correo);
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
