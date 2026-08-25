package com.citasmedicas.backend.service;

import com.citasmedicas.backend.entity.Cita;
import com.citasmedicas.backend.entity.Clinica;
import com.citasmedicas.backend.entity.Consulta;
import com.citasmedicas.backend.entity.Medico;
import com.citasmedicas.backend.entity.Paciente;
import com.citasmedicas.backend.entity.Receta;
import com.citasmedicas.backend.repository.AuditoriaRepository;
import com.citasmedicas.backend.repository.CitaRepository;
import com.citasmedicas.backend.repository.ConsultaRepository;
import com.citasmedicas.backend.repository.DetalleRecetaRepository;
import com.citasmedicas.backend.repository.MedicoRepository;
import com.citasmedicas.backend.repository.RecetaRepository;
import com.citasmedicas.backend.repository.SeguimientoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EliminacionDatosService {

    private final CitaRepository citaRepository;
    private final ConsultaRepository consultaRepository;
    private final RecetaRepository recetaRepository;
    private final DetalleRecetaRepository detalleRecetaRepository;
    private final SeguimientoRepository seguimientoRepository;
    private final AuditoriaRepository auditoriaRepository;
    private final MedicoRepository medicoRepository;

    public EliminacionDatosService(
            CitaRepository citaRepository,
            ConsultaRepository consultaRepository,
            RecetaRepository recetaRepository,
            DetalleRecetaRepository detalleRecetaRepository,
            SeguimientoRepository seguimientoRepository,
            AuditoriaRepository auditoriaRepository,
            MedicoRepository medicoRepository) {

        this.citaRepository = citaRepository;
        this.consultaRepository = consultaRepository;
        this.recetaRepository = recetaRepository;
        this.detalleRecetaRepository = detalleRecetaRepository;
        this.seguimientoRepository = seguimientoRepository;
        this.auditoriaRepository = auditoriaRepository;
        this.medicoRepository = medicoRepository;
    }

    /* =========================================
       PACIENTE
    ========================================= */

    @Transactional
    public void eliminarDatosPaciente(
            Paciente paciente) {

        Long idPaciente =
                paciente.getIdPaciente();

        Long idUsuario =
                paciente.getUsuario()
                        .getIdUsuario();

        seguimientoRepository.deleteAllInBatch(
                seguimientoRepository
                        .findByPacienteIdPaciente(
                                idPaciente
                        )
        );

        eliminarCitas(
                citaRepository
                        .findByPacienteIdPaciente(
                                idPaciente
                        )
        );

        eliminarAuditoriaUsuario(
                idUsuario
        );
    }

    /* =========================================
       MÉDICO
    ========================================= */

    @Transactional
    public void eliminarDatosMedico(
            Medico medico) {

        Long idMedico =
                medico.getIdMedico();

        Long idUsuario =
                medico.getUsuario()
                        .getIdUsuario();

        seguimientoRepository.deleteAllInBatch(
                seguimientoRepository
                        .findByMedicoIdMedico(
                                idMedico
                        )
        );

        eliminarCitas(
                citaRepository
                        .findByMedicoIdMedico(
                                idMedico
                        )
        );

        /*
         * Eliminamos las relaciones
         * medicos_clinicas.
         */
        medico.getClinicas().clear();

        medicoRepository.saveAndFlush(
                medico
        );

        eliminarAuditoriaUsuario(
                idUsuario
        );
    }

    /* =========================================
       CLÍNICA
    ========================================= */

    @Transactional
    public void eliminarDatosClinica(
            Clinica clinica) {

        Long idClinica =
                clinica.getIdClinica();

        /*
         * Eliminamos citas y todo lo
         * relacionado con esas citas.
         */
        eliminarCitas(
                citaRepository
                        .findByClinicaIdClinica(
                                idClinica
                        )
        );

        /*
         * Quitamos la clínica de todos
         * los médicos que la tengan.
         */
        List<Medico> medicos =
                medicoRepository.findAll();

        boolean huboCambios =
                false;

        for (Medico medico : medicos) {

            boolean eliminada =
                    medico.getClinicas()
                            .removeIf(
                                    item ->
                                            item.getIdClinica()
                                                    .equals(
                                                            idClinica
                                                    )
                            );

            if (eliminada) {
                huboCambios = true;
            }
        }

        if (huboCambios) {

            medicoRepository.saveAll(
                    medicos
            );

            medicoRepository.flush();
        }
    }

    /* =========================================
       CITAS
    ========================================= */

    private void eliminarCitas(
            List<Cita> citas) {

        for (Cita cita : citas) {

            consultaRepository
                    .findByCitaIdCita(
                            cita.getIdCita()
                    )
                    .ifPresent(
                            this::eliminarConsulta
                    );

            citaRepository.delete(
                    cita
            );

            citaRepository.flush();
        }
    }

    /* =========================================
       CONSULTAS / RECETAS
    ========================================= */

    private void eliminarConsulta(
            Consulta consulta) {

        List<Receta> recetas =
                recetaRepository
                        .findByConsultaIdConsulta(
                                consulta.getIdConsulta()
                        );

        for (Receta receta : recetas) {

            detalleRecetaRepository
                    .deleteAllInBatch(
                            detalleRecetaRepository
                                    .findByRecetaIdReceta(
                                            receta.getIdReceta()
                                    )
                    );
        }

        if (!recetas.isEmpty()) {

            recetaRepository
                    .deleteAllInBatch(
                            recetas
                    );
        }

        consultaRepository.delete(
                consulta
        );

        consultaRepository.flush();
    }

    /* =========================================
       AUDITORÍA
    ========================================= */

    private void eliminarAuditoriaUsuario(
            Long idUsuario) {

        auditoriaRepository
                .deleteAllInBatch(
                        auditoriaRepository
                                .findByUsuarioIdUsuarioOrderByFechaDesc(
                                        idUsuario
                                )
                );
    }
}

