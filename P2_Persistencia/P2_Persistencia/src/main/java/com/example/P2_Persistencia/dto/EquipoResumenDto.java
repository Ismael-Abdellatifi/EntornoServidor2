package com.example.P2_Persistencia.dto;
// Datos para la vista de equipos, con cuántos jugadores tiene cada uno
public record EquipoResumenDto(
        Long id,
        String nombre,
        String ciudad,
        String estadio,
        Long numJugadores
) {
}
