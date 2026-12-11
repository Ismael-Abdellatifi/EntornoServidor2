package com.example.P2_Persistencia.excepciones;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

// Aquí se recogen los errores de todos los controladores en un solo sitio,
// así no tengo que poner try-catch en cada uno.
@ControllerAdvice
public class ManejadorErrores {
    @ExceptionHandler(RecusoNoEncontrado.class)
    public ModelAndView noEncontrado(RecusoNoEncontrado e){
        ModelAndView mv = new ModelAndView("error/404");
        mv.addObject("mensaje", e.getMessage());
        return mv;
    }
// Cuando la base de datos no deja hacer algo -> página 409.
    // Por ejemplo borrar un equipo que todavía tiene jugadores,
    // o repetir un dorsal en el mismo equipo.
/*
 * [CHECKLIST DE DEPURACIÓN — Manejo de errores]
 * - Breakpoint en conflicto(): al borrar el Real Madrid (tiene jugadores) se captura
 *   DataIntegrityViolationException y sale mi página con HTTP 409.
 * - Probado borrar el Real Betis (sin jugadores): se borra bien y redirige con 302.
 * - Probado /jugadores/9999/editar: salta RecursoNoEncontradoException y sale el 404.
 */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ModelAndView conflicto(DataIntegrityViolationException e){
        ModelAndView mv = new ModelAndView("error/409");
        mv.addObject("mensaje",
                "No se puede hacer esta operacion por que hay datos relacionados" +
                "o algun valor esta repetido");
        mv.setStatus(HttpStatus.CONFLICT);
        return mv;
    }
}
