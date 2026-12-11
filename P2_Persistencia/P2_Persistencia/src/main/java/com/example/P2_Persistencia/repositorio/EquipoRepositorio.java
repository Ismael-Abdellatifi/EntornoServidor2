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
    /*
     * [CHECKLIST DE DEPURACIÓN — EquipoRepositorio]
     * - Consola (show-sql=true): la vista de equipos lanza 1 sola consulta con LEFT JOIN + GROUP BY.
     * - Gracias al LEFT JOIN el Real Betis (sin jugadores) aparece con 0 jugadores.
     * - Proyección directa al DTO EquipoResumenDto con "SELECT new ...".
     */
    List<EquipoResumenDto> listarConNumeroJugadores();
}
