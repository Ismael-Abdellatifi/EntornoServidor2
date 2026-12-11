package com.example.P2_Persistencia.modelos;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;
// Tabla de competiciones (LaLiga, Copa del Rey, Champions...).
// No se puede repetir la misma competición en la misma temporada.
/*
 * [CHECKLIST DE DEPURACIÓN — Entidad Competicion]
 * - Restricción única uk_competicion_nombre_temporada creada en MySQL.
 * - Lado inverso de la N:M (mappedBy = "competiciones"): la tabla intermedia la gestiona Equipo.
 */
@Entity
@Table(name = "competiciones",
uniqueConstraints = @UniqueConstraint(
        name = "uk_competicion_nombre_temporada",
        columnNames = {"nombre", "temporada"}))
@Getter
@Setter
@NoArgsConstructor
public class Competicion {
    // Clave primaria autoincremental
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 80)
    // Por ejemplo "2026/27"
    private String nombre;
    @Column(nullable = false, length = 9)
    private String temporada;
    // Equipos que juegan esta competición.
    // La relación se guarda desde Equipo, aquí solo se consulta.
    @ManyToMany(mappedBy = "competiciones")
    private Set<Equipo>equipos = new HashSet<>();
    // Constructor para meter los datos de prueba al arrancar

    public Competicion(String nombre, String temporada) {
        this.nombre = nombre;
        this.temporada = temporada;
    }
}
