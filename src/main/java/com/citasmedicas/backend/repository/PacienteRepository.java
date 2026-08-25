package com.citasmedicas.backend.repository;

import com.citasmedicas.backend.entity.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PacienteRepository
        extends JpaRepository<Paciente, Long> {

    Optional<Paciente> findByCodigoPaciente(
            String codigoPaciente
    );

    boolean existsByCodigoPaciente(
            String codigoPaciente
    );

    Optional<Paciente> findByUsuarioIdUsuario(
            Long idUsuario
    );
}