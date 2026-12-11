package com.example.P2_Persistencia.modelos;
// Estados en los que puede estar un jugador.
// No crea tabla, se guarda como texto en la tabla jugadores.
public enum EstadoJugador {
    DISPONIBLE("Disponible"),
    LESIONADO("Lesionado"),
    SANCIONADO("Sancionado");
    // Texto que se enseña en la web
    private final String etiqueta;
    EstadoJugador(String etiqueta) {
        this.etiqueta = etiqueta;
    }
    public String getEtiqueta() {
        return etiqueta;
    }
}
