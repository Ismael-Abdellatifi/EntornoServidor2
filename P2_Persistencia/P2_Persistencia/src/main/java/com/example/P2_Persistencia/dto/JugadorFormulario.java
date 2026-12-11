package com.example.P2_Persistencia.dto;

import com.example.P2_Persistencia.modelos.EstadoJugador;
import com.example.P2_Persistencia.modelos.Posicion;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

// Datos que llegan del formulario de alta y edición de jugador.
// No uso la entidad directamente en el formulario, uso este DTO.
// Las anotaciones comprueban que los datos son correctos antes de guardar.
@Getter
@Setter
@NoArgsConstructor
public class JugadorFormulario {
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 60, message = "Maximo 60 caracteres")
    private String nombre;
    @NotBlank(message = "Los apellidos son Obligatorios")
    @Size(max = 80, message = "Maximo 80 caracteres")
    private String apellidos;
    @NotNull(message = "El dorsal es obligatorio")
    @Min(value = 1, message = "El dorsal tiene que ser entre 1 y 99")
    @Max(value = 99, message = "El dorsal tiene que ser entre 1 y 99")
    private Integer dorsal;
    // El input type="date" manda la fecha como 2002-11-25
    @NotNull(message = "La fecha de nacimiento es obligatoria")
    @Past(message = "La fecha tiene que ser anterior a hoy")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaNacimiento;
    @NotNull(message = "Elige una posicion")
    private Posicion  posicion;
    @NotNull(message = "Elige un estado")
    private EstadoJugador estadoJugador = EstadoJugador.DISPONIBLE;
    // Solo guardo el id del equipo elegido en el desplegable
    @NotNull(message = "Elige un equipo")
    private Long equipoId;
}
