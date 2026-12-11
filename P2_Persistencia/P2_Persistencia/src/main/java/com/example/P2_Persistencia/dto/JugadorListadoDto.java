package com.example.P2_Persistencia.dto;

import com.example.P2_Persistencia.modelos.EstadoJugador;
import com.example.P2_Persistencia.modelos.Posicion;

import java.time.LocalDate;
// Datos que se enseñan en la tabla del listado de jugadores.
// Ya trae el nombre del equipo, así la vista no tiene que ir a buscarlo
// (con open-in-view=false daría LazyInitializationException).
public record JugadorListadoDto(
        Long id,
        String nombre,
        String apellidos,
        Integer dorsal,
        LocalDate fechaNacimiento,
        Posicion posicion,
        EstadoJugador estadoJugador,
        Long equipoId,
        String equipoNombre

) {
}
