package com.citasmedicas.backend.service;

import com.citasmedicas.backend.dto.ConsultaRequest;
import com.citasmedicas.backend.dto.ConsultaResponse;

import com.citasmedicas.backend.entity.Cita;
import com.citasmedicas.backend.entity.Consulta;
import com.citasmedicas.backend.entity.DetalleReceta;
import com.citasmedicas.backend.entity.EstadoCita;
import com.citasmedicas.backend.entity.Medicamento;
import com.citasmedicas.backend.entity.Medico;
import com.citasmedicas.backend.entity.Paciente;
import com.citasmedicas.backend.entity.Receta;
import com.citasmedicas.backend.entity.Rol;
import com.citasmedicas.backend.entity.Usuario;

import com.citasmedicas.backend.repository.CitaRepository;
import com.citasmedicas.backend.repository.ConsultaRepository;
import com.citasmedicas.backend.repository.DetalleRecetaRepository;
import com.citasmedicas.backend.repository.MedicamentoRepository;
import com.citasmedicas.backend.repository.RecetaRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ConsultaService {

    private final ConsultaRepository consultaRepository;
    private final CitaRepository citaRepository;
    private final RecetaRepository recetaRepository;
    private final DetalleRecetaRepository detalleRecetaRepository;
    private final MedicamentoRepository medicamentoRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public ConsultaService(
            ConsultaRepository consultaRepository,
            CitaRepository citaRepository,
            RecetaRepository recetaRepository,
            DetalleRecetaRepository detalleRecetaRepository,
            MedicamentoRepository medicamentoRepository,
            UsuarioAutenticadoService usuarioAutenticadoService) {

        this.consultaRepository =
                consultaRepository;

        this.citaRepository =
                citaRepository;

        this.recetaRepository =
                recetaRepository;

        this.detalleRecetaRepository =
                detalleRecetaRepository;

        this.medicamentoRepository =
                medicamentoRepository;

        this.usuarioAutenticadoService =
                usuarioAutenticadoService;
    }

    /* =========================================
       REGISTRAR CONSULTA
    ========================================= */

    @Transactional
    public ConsultaResponse registrarConsulta(
            ConsultaRequest request) {

        Usuario usuario =
                usuarioAutenticadoService
                        .obtenerUsuarioActual();

        validarRolClinico(
                usuario
        );

        Cita cita =
                citaRepository
                        .findById(
                                request.getIdCita()
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "La cita no existe"
                                )
                        );

        /*
         * Si es médico, solamente puede
         * atender una cita asignada a él.
         */
        validarAccesoCita(
                cita,
                usuario
        );

        if (
                cita.getEstado() !=
                        EstadoCita.CONFIRMADA
        ) {

            throw new RuntimeException(
                    "Solo se pueden registrar consultas "
                    + "para citas confirmadas"
            );
        }

        if (
                consultaRepository
                        .existsByCitaIdCita(
                                request.getIdCita()
                        )
        ) {

            throw new RuntimeException(
                    "Esta cita ya tiene una consulta registrada"
            );
        }

        Consulta consulta =
                new Consulta();

        consulta.setCita(
                cita
        );

        consulta.setDiagnostico(
                request
                        .getDiagnostico()
                        .trim()
        );

        if (
                request.getObservaciones() !=
                        null
        ) {

            consulta.setObservaciones(
                    request
                            .getObservaciones()
                            .trim()
            );

        } else {

            consulta.setObservaciones(
                    null
            );
        }

        Consulta guardada =
                consultaRepository.save(
                        consulta
                );

        /*
         * Al finalizar la consulta,
         * la cita queda atendida.
         */
        cita.setEstado(
                EstadoCita.ATENDIDA
        );

        citaRepository.save(
                cita
        );

        return convertirResponse(
                guardada
        );
    }

    /* =========================================
       LISTAR CONSULTAS

       ADMIN:
       todas.

       MÉDICO:
       solamente las propias.
    ========================================= */

    @Transactional(readOnly = true)
    public List<ConsultaResponse>
    listarConsultas() {

        Usuario usuario =
                usuarioAutenticadoService
                        .obtenerUsuarioActual();

        validarRolClinico(
                usuario
        );

        return consultaRepository
                .findAll()
                .stream()

                .filter(
                        consulta ->
                                puedeVerConsulta(
                                        consulta,
                                        usuario
                                )
                )

                .map(
                        this::convertirResponse
                )

                .toList();
    }

    /* =========================================
       BUSCAR POR ID
    ========================================= */

    @Transactional(readOnly = true)
    public ConsultaResponse buscarPorId(
            Long id) {

        Usuario usuario =
                usuarioAutenticadoService
                        .obtenerUsuarioActual();

        validarRolClinico(
                usuario
        );

        Consulta consulta =
                buscarConsulta(
                        id
                );

        validarAccesoConsulta(
                consulta,
                usuario
        );

        return convertirResponse(
                consulta
        );
    }

    /* =========================================
       BUSCAR POR CITA
    ========================================= */

    @Transactional(readOnly = true)
    public ConsultaResponse buscarPorCita(
            Long idCita) {

        Usuario usuario =
                usuarioAutenticadoService
                        .obtenerUsuarioActual();

        validarRolClinico(
                usuario
        );

        Consulta consulta =
                consultaRepository
                        .findByCitaIdCita(
                                idCita
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "La cita no tiene una consulta registrada"
                                )
                        );

        validarAccesoConsulta(
                consulta,
                usuario
        );

        return convertirResponse(
                consulta
        );
    }

    /* =========================================
       ELIMINAR DEFINITIVAMENTE
    ========================================= */

    @Transactional
    public void eliminarDefinitivamente(
            Long idConsulta) {

        Usuario usuario =
                usuarioAutenticadoService
                        .obtenerUsuarioActual();

        validarRolClinico(
                usuario
        );

        Consulta consulta =
                buscarConsulta(
                        idConsulta
                );

        validarAccesoConsulta(
                consulta,
                usuario
        );

        Cita cita =
                consulta.getCita();

        List<Receta> recetas =
                recetaRepository
                        .findByConsultaIdConsulta(
                                idConsulta
                        );

        /*
         * Antes de eliminar las recetas,
         * devolvemos sus cantidades
         * al inventario.
         */
        for (
                Receta receta :
                recetas
        ) {

            List<DetalleReceta> detalles =
                    detalleRecetaRepository
                            .findByRecetaIdReceta(
                                    receta.getIdReceta()
                            );

            for (
                    DetalleReceta detalle :
                    detalles
            ) {

                Medicamento medicamento =
                        detalle.getMedicamento();

                int existencia =
                        medicamento.getExistencia() != null
                                ? medicamento.getExistencia()
                                : 0;

                int cantidad =
                        detalle.getCantidad() != null
                                ? detalle.getCantidad()
                                : 0;

                medicamento.setExistencia(
                        existencia +
                        cantidad
                );

                medicamentoRepository.save(
                        medicamento
                );
            }

            if (!detalles.isEmpty()) {

                detalleRecetaRepository
                        .deleteAllInBatch(
                                detalles
                        );
            }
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

        /*
         * Si quitamos la consulta,
         * la cita regresa a confirmada.
         */
        if (
                cita.getEstado() ==
                        EstadoCita.ATENDIDA
        ) {

            cita.setEstado(
                    EstadoCita.CONFIRMADA
            );

            citaRepository.save(
                    cita
            );
        }
    }

    /* =========================================
       SEGURIDAD
    ========================================= */

    private void validarRolClinico(
            Usuario usuario) {

        if (
                usuario.getRol() !=
                        Rol.ADMINISTRADOR
                &&
                usuario.getRol() !=
                        Rol.MEDICO
        ) {

            throw new AccessDeniedException(
                    "No tienes permisos para acceder a consultas médicas"
            );
        }
    }

    private void validarAccesoCita(
            Cita cita,
            Usuario usuario) {

        /*
         * Administrador puede supervisar
         * cualquier cita.
         */
        if (
                usuario.getRol() ==
                        Rol.ADMINISTRADOR
        ) {

            return;
        }

        /*
         * Médico:
         * la cita debe pertenecerle.
         */
        if (
                usuario.getRol() ==
                        Rol.MEDICO
        ) {

            boolean pertenece =
                    cita
                            .getMedico()
                            .getUsuario()
                            .getIdUsuario()
                            .equals(
                                    usuario.getIdUsuario()
                            );

            if (!pertenece) {

                throw new AccessDeniedException(
                        "No puedes atender una cita asignada a otro médico"
                );
            }

            return;
        }

        throw new AccessDeniedException(
                "No tienes permisos para acceder a esta cita"
        );
    }

    private boolean puedeVerConsulta(
            Consulta consulta,
            Usuario usuario) {

        if (
                usuario.getRol() ==
                        Rol.ADMINISTRADOR
        ) {

            return true;
        }

        if (
                usuario.getRol() ==
                        Rol.MEDICO
        ) {

            return consulta
                    .getCita()
                    .getMedico()
                    .getUsuario()
                    .getIdUsuario()
                    .equals(
                            usuario.getIdUsuario()
                    );
        }

        return false;
    }

    private void validarAccesoConsulta(
            Consulta consulta,
            Usuario usuario) {

        if (
                !puedeVerConsulta(
                        consulta,
                        usuario
                )
        ) {

            throw new AccessDeniedException(
                    "No tienes permiso para acceder a esta consulta"
            );
        }
    }

    /* =========================================
       BUSCAR ENTITY
    ========================================= */

    private Consulta buscarConsulta(
            Long id) {

        return consultaRepository
                .findById(
                        id
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Consulta no encontrada"
                        )
                );
    }

    /* =========================================
       RESPONSE
    ========================================= */

    private ConsultaResponse convertirResponse(
            Consulta consulta) {

        Cita cita =
                consulta.getCita();

        Paciente paciente =
                cita.getPaciente();

        Medico medico =
                cita.getMedico();

        String nombrePaciente =
                paciente
                        .getUsuario()
                        .getNombre()
                +
                " "
                +
                paciente
                        .getUsuario()
                        .getApellido();

        String nombreMedico =
                medico
                        .getUsuario()
                        .getNombre()
                +
                " "
                +
                medico
                        .getUsuario()
                        .getApellido();

        String codigoCita =
                String.format(
                        "CIT-%06d",
                        cita.getIdCita()
                );

        return new ConsultaResponse(
                consulta.getIdConsulta(),
                cita.getIdCita(),
                codigoCita,
                nombrePaciente,
                nombreMedico,
                consulta.getDiagnostico(),
                consulta.getObservaciones(),
                consulta.getFechaConsulta()
        );
    }
}