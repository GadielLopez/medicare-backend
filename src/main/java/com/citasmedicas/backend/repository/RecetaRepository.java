package com.citasmedicas.backend.repository;

import com.citasmedicas.backend.entity.Receta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecetaRepository
        extends JpaRepository<Receta, Long> {

    List<Receta> findByConsultaIdConsulta(Long idConsulta);
}