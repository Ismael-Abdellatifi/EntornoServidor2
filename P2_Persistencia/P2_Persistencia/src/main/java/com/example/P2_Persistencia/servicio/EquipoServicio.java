package com.example.P2_Persistencia.servicio;


import com.example.P2_Persistencia.dto.EquipoFormulario;
import com.example.P2_Persistencia.dto.EquipoResumenDto;
import com.example.P2_Persistencia.excepciones.RecusoNoEncontrado;
import com.example.P2_Persistencia.modelos.Equipo;
import com.example.P2_Persistencia.repositorio.EquipoRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Lógica de los equipos (la entidad padre)
@Service
public class EquipoServicio {
    private final EquipoRepositorio equipoRepositorio;
    public EquipoServicio(EquipoRepositorio equipoRepositorio){
        this.equipoRepositorio = equipoRepositorio;
    }
    // Equipos con cuántos jugadores tiene cada uno (para la vista de equipos)
    @Transactional(readOnly = true)
    public List<EquipoResumenDto> listarConNumeroJugadores(){
        return equipoRepositorio.listarConNumeroJugadores();
    }
// Equipos ordenados por nombre (para el desplegable del formulario y el filtro)
    @Transactional(readOnly = true)
    public List<Equipo> listarParaSelect(){
        return equipoRepositorio.findAllByOrderByNombreAsc();
    }
// Para avisar en el formulario si el nombre ya existe
    @Transactional(readOnly = true)
    public boolean nombreRepetido(String nombre){
        return nombre != null && equipoRepositorio.existsByNombreIgnoreCase(nombre.trim());
    }
    // Crea un equipo nuevo
    @Transactional
    public void crear(EquipoFormulario f){
        Equipo e = new Equipo(f.getNombre().trim(), f.getCiudad().trim(),
                f.getEstadio(), f.getAnioFundacion());
        equipoRepositorio.save(e);
    }
    // Borra un equipo.
    // Si tiene jugadores la base de datos no deja borrarlo y salta
    /*
     * [CHECKLIST DE DEPURACIÓN — EquipoServicio]
     * - Breakpoint en borrar() con el Real Madrid: el DELETE falla por la FK de jugadores,
     *   salta DataIntegrityViolationException y ManejadorErrores enseña el 409.
     * - Breakpoint en borrar() con el Real Betis: se borra y la transacción hace commit.
     * - Con un id que no existe salta RecusoNoEncontrado -> página 404.
     */
    @Transactional
    public void borrar(Long id){
        Equipo e = equipoRepositorio.findById(id).orElseThrow(()-> new RecusoNoEncontrado("No existe ningun equipo con id "+ id));
        equipoRepositorio.delete(e);
    }
}