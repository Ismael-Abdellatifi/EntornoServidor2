package com.example.P2_Persistencia.controlador;

import com.example.P2_Persistencia.dto.JugadorFormulario;
import com.example.P2_Persistencia.dto.JugadorListadoDto;
import com.example.P2_Persistencia.modelos.EstadoJugador;
import com.example.P2_Persistencia.modelos.Posicion;
import com.example.P2_Persistencia.servicio.EquipoServicio;
import com.example.P2_Persistencia.servicio.JugadorServicio;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Controlador de jugadores.
// Solo recibe las peticiones, llama al servicio y elige la vista.
// No toca los repositorios ni tiene lógica de negocio.
@Controller
public class ControladorJugador {

    private final JugadorServicio jugadorServicio;
    private final EquipoServicio equipoServicio;

    // Inyección por constructor
    public ControladorJugador(JugadorServicio jugadorServicio, EquipoServicio equipoServicio) {
        this.jugadorServicio = jugadorServicio;
        this.equipoServicio = equipoServicio;
    }

    // La página de inicio manda directamente al listado
    @GetMapping("/")
    public String inicio() {
        return "redirect:/jugadores";
    }

    // Listado paginado con filtros.
    // Por defecto 8 por página y ordenado por apellidos.
    @GetMapping("/jugadores")
    public String listar(@RequestParam(required = false) String texto,
                         @RequestParam(required = false) Long equipoId,
                         @RequestParam(required = false) EstadoJugador estado,
                         @PageableDefault(size = 8, sort = "apellidos") Pageable pageable,
                         Model model) {

        Page<JugadorListadoDto> pagina = jugadorServicio.buscar(texto, equipoId, estado, pageable);

        // Saco por qué columna se está ordenando para los enlaces de la tabla
        Sort.Order orden = pageable.getSort().stream().findFirst().orElse(null);
        String ordenCampo = (orden != null) ? orden.getProperty() : "apellidos";
        String ordenDir = (orden != null && orden.isDescending()) ? "desc" : "asc";

        model.addAttribute("pagina", pagina);
        model.addAttribute("texto", texto);
        model.addAttribute("equipoId", equipoId);
        model.addAttribute("estado", estado);
        model.addAttribute("ordenCampo", ordenCampo);
        model.addAttribute("ordenDir", ordenDir);
        // Para los desplegables del filtro
        model.addAttribute("equipos", equipoServicio.listarParaSelect());
        model.addAttribute("estados", EstadoJugador.values());
        return "jugadores/lista";
    }

    // Enseña el formulario vacío para crear un jugador
    @GetMapping("/jugadores/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("formulario", new JugadorFormulario());
        cargarListas(model);
        return "jugadores/formulario";
    }
    /*
     * [CHECKLIST DE DEPURACIÓN — Controlador]
     * - Breakpoint en crear(): con el formulario vacío, resultado.hasErrors() es true,
     *   vuelve al formulario con los mensajes y los desplegables siguen cargados.
     * - Probado dorsal repetido (Real Madrid, dorsal 9): sale "Este dorsal ya lo tiene otro jugador".
     * - En la pestaña Network del navegador, al guardar bien responde 302 (POST/Redirect/GET).
     * - Probado GET /jugadores/9999/editar: sale mi página 404.
     * - Patrón aplicado: MVC sin llamar a repositorios + DTO de entrada (JugadorFormulario).
     */
    // Guarda un jugador nuevo
    @PostMapping("/jugadores")
    public String crear(@Valid @ModelAttribute("formulario") JugadorFormulario formulario,
                        BindingResult resultado,
                        Model model,
                        RedirectAttributes redirectAttributes) {

        // Compruebo que el dorsal no esté cogido en ese equipo
        if (jugadorServicio.dorsalOcupado(formulario.getEquipoId(), formulario.getDorsal(), null)) {
            resultado.rejectValue("dorsal", "duplicado", "Este dorsal ya lo tiene otro jugador");
        }

        // Si hay errores vuelvo al formulario con los datos que puso el usuario
        // y vuelvo a cargar los desplegables (si no saldrían vacíos)
        if (resultado.hasErrors()) {
            cargarListas(model);
            return "jugadores/formulario";
        }

        jugadorServicio.crear(formulario);
        redirectAttributes.addFlashAttribute("mensaje", "Jugador creado correctamente");
        // POST/Redirect/GET: redirijo para que al recargar no se vuelva a enviar
        return "redirect:/jugadores";
    }

    // Enseña el formulario con los datos del jugador para editarlo.
    // Si el id no existe el servicio lanza la excepción y sale el 404.
    @GetMapping("/jugadores/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("formulario", jugadorServicio.obtenerParaEditar(id));
        model.addAttribute("jugadorId", id);
        cargarListas(model);
        return "jugadores/formulario";
    }

    // Guarda los cambios de un jugador
    @PostMapping("/jugadores/{id}")
    public String actualizar(@PathVariable Long id,
                             @Valid @ModelAttribute("formulario") JugadorFormulario formulario,
                             BindingResult resultado,
                             Model model,
                             RedirectAttributes redirectAttributes) {

        if (jugadorServicio.dorsalOcupado(formulario.getEquipoId(), formulario.getDorsal(), id)) {
            resultado.rejectValue("dorsal", "duplicado", "Este dorsal ya lo tiene otro jugador");
        }

        if (resultado.hasErrors()) {
            model.addAttribute("jugadorId", id);
            cargarListas(model);
            return "jugadores/formulario";
        }

        jugadorServicio.actualizar(id, formulario);
        redirectAttributes.addFlashAttribute("mensaje", "Jugador actualizado correctamente");
        return "redirect:/jugadores";
    }

    // Acción rápida: cambiar el estado desde el listado.
    // Recibo también los filtros y la página para volver al mismo sitio.
    @PostMapping("/jugadores/{id}/estado")
    public String cambiarEstado(@PathVariable Long id,
                                @RequestParam EstadoJugador nuevoEstado,
                                @RequestParam(required = false) String texto,
                                @RequestParam(required = false) Long equipoId,
                                @RequestParam(required = false) EstadoJugador estado,
                                @RequestParam(required = false) Integer page,
                                @RequestParam(required = false) String sort,
                                RedirectAttributes redirectAttributes) {

        jugadorServicio.cambiarEstado(id, nuevoEstado);
        redirectAttributes.addFlashAttribute("mensaje", "Estado cambiado a " + nuevoEstado.getEtiqueta());
        return volverAlListado(redirectAttributes, texto, equipoId, estado, page, sort);
    }

    // Borrar un jugador (siempre por POST, nunca con un enlace)
    @PostMapping("/jugadores/{id}/borrar")
    public String borrar(@PathVariable Long id,
                         @RequestParam(required = false) String texto,
                         @RequestParam(required = false) Long equipoId,
                         @RequestParam(required = false) EstadoJugador estado,
                         @RequestParam(required = false) Integer page,
                         @RequestParam(required = false) String sort,
                         RedirectAttributes redirectAttributes) {

        jugadorServicio.borrar(id);
        redirectAttributes.addFlashAttribute("mensaje", "Jugador borrado");
        return volverAlListado(redirectAttributes, texto, equipoId, estado, page, sort);
    }

    // ---- Métodos privados de ayuda ----

    // Carga los desplegables del formulario
    private void cargarListas(Model model) {
        model.addAttribute("equipos", equipoServicio.listarParaSelect());
        model.addAttribute("posiciones", Posicion.values());
        model.addAttribute("estados", EstadoJugador.values());
    }

    // Redirige al listado manteniendo filtros, página y orden en la URL
    private String volverAlListado(RedirectAttributes ra, String texto, Long equipoId,
                                   EstadoJugador estado, Integer page, String sort) {
        if (texto != null && !texto.isBlank()) ra.addAttribute("texto", texto);
        if (equipoId != null) ra.addAttribute("equipoId", equipoId);
        if (estado != null) ra.addAttribute("estado", estado);
        if (page != null) ra.addAttribute("page", page);
        if (sort != null && !sort.isBlank()) ra.addAttribute("sort", sort);
        return "redirect:/jugadores";
    }
}