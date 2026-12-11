package com.example.P2_Persistencia.modelos;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
// Tabla de jugadores. Es la entidad principal de la app.
// Un jugador pertenece a un solo equipo.
// No puede haber dos jugadores con el mismo dorsal en el mismo equipo.
/*
 * [CHECKLIST DE DEPURACIÓN — Entidad Jugador]
 * - Al arrancar, en consola sale el CREATE TABLE jugadores con la FK equipo_id
 *   y la restricción única uk_jugador_equipo_dorsal (dorsal + equipo).
 * - posicion y estado_jugador se guardan como texto (EnumType.STRING), comprobado en MySQL.
 * - fecha_nacimiento (LocalDate) se guarda como columna DATE.
 * - @ManyToOne LAZY: el equipo no se carga hasta que se usa (solo dentro de @Transactional).
 */
@Entity
@Table(name = "jugadores",
uniqueConstraints = @UniqueConstraint(name = "uk_jugador_equipo_dorsal",
columnNames = {"equipo_id", "dorsal"}))
@Getter
@Setter
@NoArgsConstructor
public class Jugador {
    // Clave primaria autoincremental
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 60)
    private String nombre;
    @Column(nullable = false, length = 80)
    private String apellidos;
    @Column(nullable = false)
    private Integer dorsal;
    // LocalDate se mapea automáticamente a una columna de tipo DATE
    @Column(name = "fecha_nacimiento", nullable = false)
    private LocalDate fechaNacimiento;
    // Se guarda como texto, por ejemplo "DELANTERO"
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Posicion posicion;
    // Estado del jugador, cuando se crea empieza como DISPONIBLE
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoJugador estadoJugador = EstadoJugador.DISPONIBLE;
    // Equipo al que pertenece (relación muchos a 1).
    // Es LAZY para que no cargue el equipo hasta que lo necesite.
    // Todo jugador tiene que tener equipo.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipo_id", nullable = false)
    private Equipo equipo;
    // Constructor para meter los datos de prueba al arrancar

    public Jugador(String nombre, String apellidos, Integer dorsal, LocalDate fechaNacimiento, Posicion posicion, EstadoJugador estadoJugador, Equipo equipo) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.dorsal = dorsal;
        this.fechaNacimiento = fechaNacimiento;
        this.posicion = posicion;
        this.estadoJugador = estadoJugador;
        this.equipo = equipo;
    }
}
