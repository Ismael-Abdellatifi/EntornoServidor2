package com.example.P2_Persistencia.repositorio;

import com.example.P2_Persistencia.modelos.Competicion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CompeticionRepositorio extends JpaRepository<Competicion, Long> {
    // Derived Query: competiciones ordenadas por nombre
    List<Competicion> findAllByOrderByNombreAsc();
}
