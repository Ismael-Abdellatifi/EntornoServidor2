package com.example.P2_Persistencia.servicio;


import com.example.P2_Persistencia.dto.JugadorFormulario;
import com.example.P2_Persistencia.dto.JugadorListadoDto;
import com.example.P2_Persistencia.excepciones.RecusoNoEncontrado;
import com.example.P2_Persistencia.modelos.Equipo;
import com.example.P2_Persistencia.modelos.EstadoJugador;
import com.example.P2_Persistencia.modelos.Jugador;
import com.example.P2_Persistencia.repositorio.EquipoRepositorio;
import com.example.P2_Persistencia.repositorio.JugadorRepositorio;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Aquí va toda la lógica de los jugadores.
// El controlador solo llama a estos métodos, nunca a los repositorios.
@Service
public class JugadorServicio {

   private final JugadorRepositorio jugadorRepositorio;
   private final EquipoRepositorio equipoRepositorio;
    // Inyección por constructor
    public JugadorServicio(JugadorRepositorio jugadorRepositorio, EquipoRepositorio equipoRepositorio){
    this.jugadorRepositorio = jugadorRepositorio;
    this.equipoRepositorio  =equipoRepositorio;
    }
    // Listado con filtros y paginación.
    // Si el texto viene vacío lo dejo en "" para que lo encuentre todo.
    @Transactional(readOnly = true)
    public Page<JugadorListadoDto> buscar(String texto, Long equipoId, EstadoJugador estadoJugador, Pageable pageable){
        String textoLimpio = (texto == null) ? "" : texto.trim();
        return jugadorRepositorio.buscarConFiltros(textoLimpio, equipoId, estadoJugador, pageable);
    }
    // Carga un jugador y lo pasa al formulario para editarlo.
    // Leo el equipo aquí dentro, porque fuera de la transacción
    // daría LazyInitializationException (open-in-view=false).
    @Transactional(readOnly = true)
    public JugadorFormulario obtenerParaEditar(Long id) {
        Jugador j = buscarJugador(id);

        JugadorFormulario f = new JugadorFormulario();
        f.setNombre(j.getNombre());
        f.setApellidos(j.getApellidos());
        f.setDorsal(j.getDorsal());
        f.setFechaNacimiento(j.getFechaNacimiento());
        f.setPosicion(j.getPosicion());
        f.setEstadoJugador(j.getEstadoJugador());
        f.setEquipoId(j.getEquipo().getId());
        return f;
    }

    // Crea un jugador nuevo con los datos del formulario
    @Transactional
    public void crear(JugadorFormulario f) {
        Jugador j = new Jugador();
        copiarDatos(f, j);
        jugadorRepositorio.save(j);
    }

    // Actualiza un jugador que ya existe.
    // No hace falta llamar a save: al acabar el método Hibernate
    // ve que ha cambiado y hace el UPDATE solo.
    @Transactional
    public void actualizar(Long id, JugadorFormulario f) {
        Jugador j = buscarJugador(id);
        copiarDatos(f, j);
    }
    /*
     * [CHECKLIST DE DEPURACIÓN — Servicio]
     * - Breakpoint en cambiarEstado(): el jugador llega cargado dentro de @Transactional y,
     *   al terminar el método, en consola sale el UPDATE sin llamar a save() (dirty checking).
     * - Breakpoint en obtenerParaEditar(): el equipo (LAZY) se lee dentro de la transacción,
     *   así con open-in-view=false no salta LazyInitializationException.
     * - Patrón aplicado: capa de servicio + inyección por constructor + responsabilidad única.
     */
    // Acción rápida: cambiar solo el estado (Disponible, Lesionado, Sancionado)
    @Transactional
    public void cambiarEstado(Long id, EstadoJugador nuevoEstado) {
        Jugador j = buscarJugador(id);
        j.setEstadoJugador(nuevoEstado);
    }

    // Borra un jugador
    @Transactional
    public void borrar(Long id) {
        Jugador j = buscarJugador(id);
        jugadorRepositorio.delete(j);
    }

    // Comprueba si el dorsal ya lo tiene otro jugador del mismo equipo.
    // Si estoy editando y el jugador sigue con su mismo dorsal y equipo, no cuenta.
    @Transactional(readOnly = true)
    public boolean dorsalOcupado(Long equipoId, Integer dorsal, Long idActual) {
        if (equipoId == null || dorsal == null) {
            return false;
        }
        if (idActual != null) {
            Jugador actual = buscarJugador(idActual);
            if (actual.getEquipo().getId().equals(equipoId) && actual.getDorsal().equals(dorsal)) {
                return false;
            }
        }
        return jugadorRepositorio.existsByEquipoIdAndDorsal(equipoId, dorsal);
    }

    // ---- Métodos privados de ayuda ----

    // Busca por id y si no existe lanza la excepción -> página 404
    private Jugador buscarJugador(Long id) {
        return jugadorRepositorio.findById(id)
                .orElseThrow(() -> new RecusoNoEncontrado(
                        "No existe ningún jugador con id " + id));
    }

    // Pasa los datos del formulario a la entidad
    private void copiarDatos(JugadorFormulario f, Jugador j) {
        Equipo equipo = equipoRepositorio.findById(f.getEquipoId())
                .orElseThrow(() -> new RecusoNoEncontrado(
                        "No existe ningún equipo con id " + f.getEquipoId()));

        j.setNombre(f.getNombre().trim());
        j.setApellidos(f.getApellidos().trim());
        j.setDorsal(f.getDorsal());
        j.setFechaNacimiento(f.getFechaNacimiento());
        j.setPosicion(f.getPosicion());
        j.setEstadoJugador(f.getEstadoJugador());
        j.setEquipo(equipo);
    }
}