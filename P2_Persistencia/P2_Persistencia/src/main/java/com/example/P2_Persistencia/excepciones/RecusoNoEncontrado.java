package com.example.P2_Persistencia.excepciones;
// Excepción propia que lanzo cuando busco algo por id y no existe.
// Por ejemplo /jugadores/9999/editar
public class RecusoNoEncontrado extends RuntimeException{
    public RecusoNoEncontrado(String mensaje){
        super(mensaje);
    }
}
