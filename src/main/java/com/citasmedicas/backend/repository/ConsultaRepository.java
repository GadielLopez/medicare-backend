package com.citasmedicas.backend.repository;

import com.citasmedicas.backend.entity.Consulta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ConsultaRepository
        extends JpaRepository<Consulta, Long> {

    Optional<Consulta> findByCitaIdCita(
            Long idCita
    );

    boolean existsByCitaIdCita(
            Long idCita
    );
}