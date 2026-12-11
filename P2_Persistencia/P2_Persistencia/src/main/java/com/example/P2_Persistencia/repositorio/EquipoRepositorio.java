package com.example.P2_Persistencia.repositorio;

import com.example.P2_Persistencia.dto.EquipoResumenDto;
import com.example.P2_Persistencia.modelos.Equipo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface EquipoRepositorio extends JpaRepository<Equipo, Long> {
    // Derived Query: equipos ordenados por nombre para el desplegable del formulario
    List<Equipo> findAllByOrderByNombreAsc();
    // Derived Query: para no repetir nombres de equipo
    boolean existsByNombreIgnoreCase(String nombre);
    // Equipos con el número de jugadores que tiene cada uno.
    // Uso LEFT JOIN para que también salgan los equipos sin jugadores.
    @Query("""
            SELECT new com.example.P2_Persistencia.dto.EquipoResumenDto(
            e.id, e.nombre, e.ciudad, e.estadio, COUNT(j))
            FROM Equipo e
            LEFT JOIN e.jugadores j
            GROUP BY e.id, e.nombre, e.ciudad, e.estadio
            ORDER BY e.nombre
""")
    List<EquipoResumenDto> listarConNumeroJugadores();
}
