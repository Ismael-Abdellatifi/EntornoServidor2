package com.example.P2_Persistencia.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Datos que llegan del formulario para crear un equipo
@Getter
@Setter
@NoArgsConstructor
public class EquipoFormulario {
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 80, message = "Maximo 80 caracteres")
    private String nombre;
    @NotBlank(message = "La ciudad es obligatoria")
    @Size(max = 80, message = "Maximo 80 caracteres")
    private String ciudad;
    @Size(max = 100, message = "Maximo 100 caracteres")
    private String estadio;
    @Min(value = 1820, message = "Año no valido")
    @Max(value = 2027, message = "Año no valido")
    private Integer anioFundacion;
}
