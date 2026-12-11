package com.example.P2_Persistencia.controlador;

import com.example.P2_Persistencia.dto.EquipoFormulario;
import com.example.P2_Persistencia.servicio.EquipoServicio;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Controlador de equipos (la entidad padre).
// En una misma página se ven los equipos, se crean y se borran.
@Controller
@RequestMapping("/equipos")
public class ControladorEquipo {
    private final EquipoServicio equipoServicio;
    public ControladorEquipo(EquipoServicio equipoServicio){
        this.equipoServicio = equipoServicio;
    }
    // Lista de equipos con cuántos jugadores tiene cada uno + formulario para crear
    @GetMapping
    public String listar(Model model){
        model.addAttribute("equipos", equipoServicio.listarConNumeroJugadores());
        model.addAttribute("formulario", new EquipoFormulario());
        return "equipos/lista";
    }
    /*
     * [CHECKLIST DE DEPURACIÓN — ControladorEquipo]
     * - Breakpoint en crear() con el formulario vacío: hasErrors() es true y se vuelve
     *   a la vista con los mensajes y la lista de equipos cargada.
     * - Probado nombre repetido ("real madrid"): sale "Ya existe un equipo con este nombre".
     * - Al crear o borrar bien, la pestaña Network muestra un 302 (POST/Redirect/GET).
     * - El controlador solo usa EquipoServicio, nunca el repositorio.
     */
    // Crea un equipo nuevo
    @PostMapping
    public String crear(@Valid @ModelAttribute("formulario") EquipoFormulario formulario, BindingResult resultado, Model model,
                        RedirectAttributes redirectAttributes){
        if (equipoServicio.nombreRepetido(formulario.getNombre())){
            resultado.rejectValue("nombre", "duplicado", "Ya existe un equipo con este nombre");
        }
        // Si hay errores vuelvo a la misma página con la lista cargada
        if (resultado.hasErrors()){
            model.addAttribute("equipos", equipoServicio.listarConNumeroJugadores());
            return "equipos/lista";
        }
        equipoServicio.crear(formulario);
        redirectAttributes.addFlashAttribute("mensaje", "Equipo Creado Correctamente");
        return "redirect:/equipos";

        }
    // Borra un equipo por POST.
    // Si tiene jugadores salta el error y ManejadorErrores enseña la página 409.
    @PostMapping("/{id}/borrar")
    public String borrar(@PathVariable Long id, RedirectAttributes redirectAttributes){
        equipoServicio.borrar(id);
        redirectAttributes.addFlashAttribute("mensaje", "Equipo Borrado");
        return "redirect:/equipos";
    }
}
