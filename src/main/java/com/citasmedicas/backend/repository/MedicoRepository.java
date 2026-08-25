package com.citasmedicas.backend.repository;

import com.citasmedicas.backend.entity.Medico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MedicoRepository
        extends JpaRepository<Medico, Long> {

    Optional<Medico> findByUsuarioIdUsuario(
            Long idUsuario
    );
}