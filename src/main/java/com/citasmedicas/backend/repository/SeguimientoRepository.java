package com.citasmedicas.backend.repository;

import com.citasmedicas.backend.entity.Seguimiento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeguimientoRepository
        extends JpaRepository<Seguimiento, Long> {

    List<Seguimiento>
    findByPacienteIdPaciente(
            Long idPaciente
    );

    List<Seguimiento>
    findByMedicoIdMedico(
            Long idMedico
    );
}