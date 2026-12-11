package com.example.P2_Persistencia.modelos;

public enum Posicion {
    // Posiciones de un jugador en el campo.
// La uso para el desplegable del formulario.
    PORTERO("Portero"),
    DEFENSA("Defensa"),
    CENTROCAMPISTA("Centrocampista"),
    DELANTERO("Delantero");
    // Texto que se enseña en la web
    private final String etiqueta;
    private Posicion(String etiqueta) {
        this.etiqueta = etiqueta;
    }
    public String getEtiqueta() {
        return etiqueta;
    }
}
