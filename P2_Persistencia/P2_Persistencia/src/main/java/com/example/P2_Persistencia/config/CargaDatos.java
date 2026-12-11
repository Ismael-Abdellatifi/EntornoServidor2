package com.example.P2_Persistencia.config;

import com.example.P2_Persistencia.modelos.Competicion;
import com.example.P2_Persistencia.modelos.Equipo;
import com.example.P2_Persistencia.modelos.EstadoJugador;
import com.example.P2_Persistencia.modelos.Jugador;
import com.example.P2_Persistencia.modelos.Posicion;
import com.example.P2_Persistencia.repositorio.CompeticionRepositorio;
import com.example.P2_Persistencia.repositorio.EquipoRepositorio;
import com.example.P2_Persistencia.repositorio.JugadorRepositorio;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Mete datos de prueba al arrancar la app.
// Solo lo hace si la tabla de equipos está vacía, así al reiniciar no se duplican
@Component
public class CargaDatos implements CommandLineRunner {
    private final JugadorRepositorio jugadorRepositorio;
    private final EquipoRepositorio equipoRepositorio;
    private final CompeticionRepositorio competicionRepositorio;
    // Inyección por constructor
    public CargaDatos(EquipoRepositorio equipoRepositorio,
                      JugadorRepositorio jugadorRepositorio,
                      CompeticionRepositorio competicionRepositorio) {
        this.equipoRepositorio = equipoRepositorio;
        this.jugadorRepositorio = jugadorRepositorio;
        this.competicionRepositorio = competicionRepositorio;
    }
    /*
     * [CHECKLIST DE DEPURACIÓN — Carga inicial]
     * - Primera ejecución con la BD vacía: se insertan 3 competiciones, 5 equipos y 25 jugadores.
     * - Segunda ejecución: equipoRepositorio.count() > 0 y no se inserta nada (no se duplica).
     * - @Transactional: si falla algún INSERT no se queda la carga a medias.
     */
    @Override
    @Transactional
    public void run(String... args) {
        // Si ya hay datos no hago nada
        if (equipoRepositorio.count() > 0){
            return;
        }
        // Competiciones
        Competicion liga = new Competicion("LaLiga", "2026/27");
        Competicion copa = new Competicion("Copa del Rey", "2026/27");
        Competicion champions = new Competicion("Champions League", "2026/27");
        competicionRepositorio.saveAll(List.of(liga, copa, champions));
// Equipos
        Equipo madrid = new Equipo("Real Madrid", "Madrid", "Santiago Bernabéu", 1902);
        Equipo barca = new Equipo("FC Barcelona", "Barcelona", "Spotify Camp Nou", 1899);
        Equipo atleti = new Equipo("Atlético de Madrid", "Madrid", "Metropolitano", 1903);
        Equipo athletic = new Equipo("Athletic Club", "Bilbao", "San Mamés", 1898);
        // Este equipo se queda sin jugadores para probar que se puede borrar
        Equipo betis = new Equipo("Real Betis", "Sevilla", "Benito Villamarín", 1907);

        // Relación N:M: en qué competiciones juega cada equipo
        for (Equipo e : List.of(madrid, barca, atleti, athletic, betis)) {
            e.addCompeticion(liga);
            e.addCompeticion(copa);
        }
        madrid.addCompeticion(champions);
        barca.addCompeticion(champions);
        atleti.addCompeticion(champions);
        athletic.addCompeticion(champions);

        equipoRepositorio.saveAll(List.of(madrid, barca, atleti, athletic, betis));
        // Jugadores (25 en total, para que haya varias páginas)
        List<Jugador> jugadores = new ArrayList<>();

        // Real Madrid
        jugadores.add(new Jugador("Thibaut", "Courtois", 1, LocalDate.of(1992, 5, 11), Posicion.PORTERO, EstadoJugador.DISPONIBLE, madrid));
        jugadores.add(new Jugador("Dani", "Carvajal", 2, LocalDate.of(1992, 1, 11), Posicion.DEFENSA, EstadoJugador.LESIONADO, madrid));
        jugadores.add(new Jugador("Antonio", "Rüdiger", 22, LocalDate.of(1993, 3, 3), Posicion.DEFENSA, EstadoJugador.DISPONIBLE, madrid));
        jugadores.add(new Jugador("Jude", "Bellingham", 5, LocalDate.of(2003, 6, 29), Posicion.CENTROCAMPISTA, EstadoJugador.DISPONIBLE, madrid));
        jugadores.add(new Jugador("Federico", "Valverde", 8, LocalDate.of(1998, 7, 22), Posicion.CENTROCAMPISTA, EstadoJugador.DISPONIBLE, madrid));
        jugadores.add(new Jugador("Kylian", "Mbappé", 9, LocalDate.of(1998, 12, 20), Posicion.DELANTERO, EstadoJugador.DISPONIBLE, madrid));
        jugadores.add(new Jugador("Vinícius", "Júnior", 7, LocalDate.of(2000, 7, 12), Posicion.DELANTERO, EstadoJugador.DISPONIBLE, madrid));

        // FC Barcelona
        jugadores.add(new Jugador("Marc-André", "ter Stegen", 1, LocalDate.of(1992, 4, 30), Posicion.PORTERO, EstadoJugador.LESIONADO, barca));
        jugadores.add(new Jugador("Ronald", "Araújo", 4, LocalDate.of(1999, 3, 7), Posicion.DEFENSA, EstadoJugador.DISPONIBLE, barca));
        jugadores.add(new Jugador("Pau", "Cubarsí", 2, LocalDate.of(2007, 1, 22), Posicion.DEFENSA, EstadoJugador.DISPONIBLE, barca));
        jugadores.add(new Jugador("Pedro", "González López", 8, LocalDate.of(2002, 11, 25), Posicion.CENTROCAMPISTA, EstadoJugador.DISPONIBLE, barca));
        jugadores.add(new Jugador("Pablo", "Páez Gavira", 6, LocalDate.of(2004, 8, 5), Posicion.CENTROCAMPISTA, EstadoJugador.DISPONIBLE, barca));
        jugadores.add(new Jugador("Lamine", "Yamal", 10, LocalDate.of(2007, 7, 13), Posicion.DELANTERO, EstadoJugador.DISPONIBLE, barca));
        jugadores.add(new Jugador("Robert", "Lewandowski", 9, LocalDate.of(1988, 8, 21), Posicion.DELANTERO, EstadoJugador.DISPONIBLE, barca));

        // Atlético de Madrid
        jugadores.add(new Jugador("Jan", "Oblak", 13, LocalDate.of(1993, 1, 7), Posicion.PORTERO, EstadoJugador.DISPONIBLE, atleti));
        jugadores.add(new Jugador("José María", "Giménez", 2, LocalDate.of(1995, 1, 20), Posicion.DEFENSA, EstadoJugador.DISPONIBLE, atleti));
        jugadores.add(new Jugador("Jorge", "Resurrección", 6, LocalDate.of(1992, 1, 8), Posicion.CENTROCAMPISTA, EstadoJugador.DISPONIBLE, atleti));
        jugadores.add(new Jugador("Pablo", "Barrios", 8, LocalDate.of(2003, 6, 15), Posicion.CENTROCAMPISTA, EstadoJugador.DISPONIBLE, atleti));
        jugadores.add(new Jugador("Antoine", "Griezmann", 7, LocalDate.of(1991, 3, 21), Posicion.DELANTERO, EstadoJugador.DISPONIBLE, atleti));
        jugadores.add(new Jugador("Julián", "Álvarez", 19, LocalDate.of(2000, 1, 31), Posicion.DELANTERO, EstadoJugador.SANCIONADO, atleti));

        // Athletic Club
        jugadores.add(new Jugador("Unai", "Simón", 1, LocalDate.of(1997, 6, 11), Posicion.PORTERO, EstadoJugador.DISPONIBLE, athletic));
        jugadores.add(new Jugador("Yeray", "Álvarez", 5, LocalDate.of(1995, 1, 24), Posicion.DEFENSA, EstadoJugador.DISPONIBLE, athletic));
        jugadores.add(new Jugador("Oihan", "Sancet", 8, LocalDate.of(2000, 4, 25), Posicion.CENTROCAMPISTA, EstadoJugador.DISPONIBLE, athletic));
        jugadores.add(new Jugador("Nico", "Williams", 10, LocalDate.of(2002, 7, 12), Posicion.DELANTERO, EstadoJugador.DISPONIBLE, athletic));
        jugadores.add(new Jugador("Iñaki", "Williams", 9, LocalDate.of(1994, 6, 15), Posicion.DELANTERO, EstadoJugador.DISPONIBLE, athletic));

        jugadorRepositorio.saveAll(jugadores);
    }
}
