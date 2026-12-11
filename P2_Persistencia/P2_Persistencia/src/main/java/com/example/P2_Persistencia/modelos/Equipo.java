package com.example.P2_Persistencia.modelos;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Tabla de equipos.
// Un equipo tiene muchos jugadores y puede jugar en varias competiciones.
// No uso @Data porque con las relaciones se puede quedar en bucle.
/*
 * [CHECKLIST DE DEPURACIÓN — Entidad Equipo]
 * - Relación 1:N con Jugador (mappedBy = "equipo") sin cascada de borrado:
 *   borrar un equipo con jugadores da error de FK y sale la página 409.
 * - Relación N:M con Competicion: en MySQL se crea la tabla equipo_competicion
 *   con las columnas equipo_id y competicion_id.
 * - addCompeticion()/removeCompeticion() mantienen sincronizados los dos lados.
 * - Sin @Data de Lombok para evitar bucles infinitos en toString/hashCode.
 */
@Entity
@Table(name = "equipos")
@Getter
@Setter
@NoArgsConstructor
public class Equipo {
    // Clave primaria autoincremental generada por la base de datos
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // No puede haber dos equipos con el mismo nombre
    @Column(nullable = false, unique = true, length = 80)
    private String nombre;
    @Column(nullable = false, length = 80)
    private String ciudad;
    @Column(length = 100)
    private String estadio;
    @Column(name = "anio_fundacion")
    private Integer anioFundacion;
    // Jugadores del equipo (relación 1 a muchos).
    // No pongo borrado en cascada para que no me deje borrar
    // un equipo que todavía tiene jugadores (sale el error 409).
    @OneToMany(mappedBy = "equipo")
    private List<Jugador> jugadores = new ArrayList<>();
    // Competiciones en las que juega (relación muchos a muchos).
    // Se crea la tabla equipo_competicion para unir las dos.
    @ManyToMany
    @JoinTable(
            name = "equipo_competicion",
            joinColumns = @JoinColumn(name = "equipo_id"),
            inverseJoinColumns = @JoinColumn(name = "competicion_id")
    )
    private Set<Competicion> competiciones = new HashSet<>();
    // Constructor para meter los datos de prueba al arrancar


    public Equipo(String nombre, String ciudad, String estadio, Integer anioFundacion) {
        this.nombre = nombre;
        this.ciudad = ciudad;
        this.estadio = estadio;
        this.anioFundacion = anioFundacion;
    }

    // Añade una competición al equipo y el equipo a la competición
    public void addCompeticion(Competicion competicion) {
        competiciones.add(competicion);
        competicion.getEquipos().add(this);
    }
    // Quita una competición del equipo y el equipo de la competición
    public void removeCompeticion(Competicion competicion) {
        competiciones.remove(competicion);
        competicion.getEquipos().remove(this);
    }
}
