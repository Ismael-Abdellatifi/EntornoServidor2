package com.example.P2_Persistencia.repositorio;

import com.example.P2_Persistencia.dto.JugadorListadoDto;
import com.example.P2_Persistencia.modelos.EstadoJugador;
import com.example.P2_Persistencia.modelos.Jugador;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.domain.Pageable;
public interface JugadorRepositorio extends JpaRepository<Jugador,Long> {
    // Listado con filtros y paginación.
    // Busca por nombre o apellidos (da igual mayúsculas o minúsculas),
    // y si me pasan equipo o estado también filtra por ellos.
    // Hago JOIN con equipo y lo paso directamente al DTO,
    // así solo sale 1 consulta para los datos + 1 para contar (sin N+1).
@Query(value = """
       SELECT new com.example.P2_Persistencia.dto.JugadorListadoDto(
       j.id, j.nombre, j.apellidos, j.dorsal, j.fechaNacimiento,
       j.posicion, j.estadoJugador, e.id, e.nombre)
       FROM Jugador j
       JOIN j.equipo e 
       WHERE LOWER(CONCAT(j.nombre, ' ', j.apellidos)) LIKE LOWER(CONCAT('%',:texto, '%'))
       AND (:equipoId IS NULL OR e.id = :equipoId)
       AND (:estado IS NULL OR j.estadoJugador = :estado)
       """,
        countQuery = """
         SELECT COUNT(j)
         FROM Jugador j 
         JOIN j.equipo e
         WHERE LOWER(CONCAT(j.nombre, ' ', j.apellidos)) LIKE LOWER(CONCAT('%', :texto, '%'))
         AND (:equipoId IS NULL OR e.id = :equipoId)
         AND (:estado IS NULL OR j.estadoJugador = :estado)
         """)
/*
 * [CHECKLIST DE DEPURACIÓN — Repositorio]
 * - Pila usada: Spring Data JPA -> Hibernate -> driver JDBC de MySQL.
 * - Consola (show-sql=true): al cargar una página del listado solo salen 2 consultas,
 *   un SELECT con JOIN que rellena el DTO y un SELECT COUNT. No hay problema N+1.
 * - Comprobado que al filtrar y cambiar de página el total de jugadores y de páginas es correcto.
 * - Combino una @Query JPQL con DTO (esta) y una Derived Query (existsByEquipoIdAndDorsal).
 */
Page<JugadorListadoDto> buscarConFiltros(@Param("texto")String texto,
                                         @Param("equipoId")Long equipoId,
                                         @Param("estado")EstadoJugador estado,
                                         Pageable pageable);
    // Derived Query: Spring crea la consulta solo con el nombre del método.
    // La uso para comprobar si un dorsal ya está cogido en un equipo.
boolean existsByEquipoIdAndDorsal(Long equipoId, Integer dorsal);
}
