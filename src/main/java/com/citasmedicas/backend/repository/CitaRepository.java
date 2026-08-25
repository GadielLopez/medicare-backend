package com.citasmedicas.backend.repository;

import com.citasmedicas.backend.entity.Cita;
import com.citasmedicas.backend.entity.EstadoCita;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;

public interface CitaRepository
        extends JpaRepository<Cita, Long> {

    /*
     * Se conserva por compatibilidad.
     */
    boolean existsByMedicoIdMedicoAndFechaAndHoraAndEstadoIn(
            Long idMedico,
            LocalDate fecha,
            LocalTime hora,
            Collection<EstadoCita> estados
    );

    /*
     * NUEVO:
     * Permite consultar todas las citas
     * de un médico durante un día.
     *
     * Con esto podemos comprobar intervalos
     * completos de una hora.
     */
    List<Cita> findByMedicoIdMedicoAndFecha(
            Long idMedico,
            LocalDate fecha
    );

    List<Cita> findByFecha(
            LocalDate fecha
    );

    List<Cita> findByMedicoIdMedico(
            Long idMedico
    );

    List<Cita> findByPacienteIdPaciente(
            Long idPaciente
    );

    List<Cita> findByClinicaIdClinica(
            Long idClinica
    );

    List<Cita> findByEstado(
            EstadoCita estado
    );
}