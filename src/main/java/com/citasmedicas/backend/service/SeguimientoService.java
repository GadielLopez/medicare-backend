package com.citasmedicas.backend.service;

import com.citasmedicas.backend.dto.SeguimientoRequest;
import com.citasmedicas.backend.dto.SeguimientoResponse;

import com.citasmedicas.backend.entity.Cita;
import com.citasmedicas.backend.entity.Consulta;
import com.citasmedicas.backend.entity.EstadoSeguimiento;
import com.citasmedicas.backend.entity.Medico;
import com.citasmedicas.backend.entity.Paciente;
import com.citasmedicas.backend.entity.Rol;
import com.citasmedicas.backend.entity.Seguimiento;
import com.citasmedicas.backend.entity.Usuario;

import com.citasmedicas.backend.repository.ConsultaRepository;
import com.citasmedicas.backend.repository.SeguimientoRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class SeguimientoService {

    private final SeguimientoRepository seguimientoRepository;
    private final ConsultaRepository consultaRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public SeguimientoService(
            SeguimientoRepository seguimientoRepository,
            ConsultaRepository consultaRepository,
            UsuarioAutenticadoService usuarioAutenticadoService) {

        this.seguimientoRepository =
                seguimientoRepository;

        this.consultaRepository =
                consultaRepository;

        this.usuarioAutenticadoService =
                usuarioAutenticadoService;
    }

    /* =========================================
       REGISTRAR
    ========================================= */

    @Transactional
    public SeguimientoResponse registrarSeguimiento(
            SeguimientoRequest request) {

        Usuario usuario =
                obtenerUsuarioClinico();

        Consulta consulta =
                consultaRepository
                        .findById(
                                request.getIdConsulta()
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "La consulta no existe"
                                )
                        );

        validarAccesoConsulta(
                consulta,
                usuario
        );

        if (
                request.getFecha() ==
                        null
        ) {

            throw new RuntimeException(
                    "La fecha del seguimiento es obligatoria"
            );
        }

        if (
                request.getFecha()
                        .isBefore(
                                LocalDate.now()
                        )
        ) {

            throw new RuntimeException(
                    "La fecha del seguimiento no puede estar en el pasado"
            );
        }

        /*
         * Si es hoy y tiene hora,
         * tampoco permitimos una hora pasada.
         */
        if (
                request.getFecha()
                        .equals(
                                LocalDate.now()
                        )
                &&
                request.getHora() !=
                        null
        ) {

            LocalDateTime fechaHora =
                    LocalDateTime.of(
                            request.getFecha(),
                            request.getHora()
                    );

            if (
                    !fechaHora.isAfter(
                            LocalDateTime.now()
                    )
            ) {

                throw new RuntimeException(
                        "La hora del seguimiento no puede estar en el pasado"
                );
            }
        }

        Cita cita =
                consulta.getCita();

        Paciente paciente =
                cita.getPaciente();

        Medico medico =
                cita.getMedico();

        Seguimiento seguimiento =
                new Seguimiento();

        seguimiento.setPaciente(
                paciente
        );

        seguimiento.setMedico(
                medico
        );

        seguimiento.setFecha(
                request.getFecha()
        );

        seguimiento.setHora(
                request.getHora()
        );

        if (
                request.getObservaciones() !=
                        null
        ) {

            seguimiento.setObservaciones(
                    request
                            .getObservaciones()
                            .trim()
            );
        }

        seguimiento.setEstado(
                EstadoSeguimiento.PROGRAMADO
        );

        Seguimiento guardado =
                seguimientoRepository.save(
                        seguimiento
                );

        return convertirResponse(
                guardado
        );
    }

    /* =========================================
       LISTAR

       ADMIN:
       todos.

       MÉDICO:
       solamente los suyos.
    ========================================= */

    @Transactional(readOnly = true)
    public List<SeguimientoResponse>
    listarSeguimientos() {

        Usuario usuario =
                obtenerUsuarioClinico();

        return seguimientoRepository
                .findAll()
                .stream()

                .filter(
                        seguimiento ->
                                puedeVerSeguimiento(
                                        seguimiento,
                                        usuario
                                )
                )

                .sorted(
                        Comparator
                                .comparing(
                                        Seguimiento::getFecha
                                )
                                .thenComparing(
                                        Seguimiento::getHora,
                                        Comparator.nullsLast(
                                                Comparator.naturalOrder()
                                        )
                                )
                )

                .map(
                        this::convertirResponse
                )

                .toList();
    }

    /* =========================================
       BUSCAR
    ========================================= */

    @Transactional(readOnly = true)
    public SeguimientoResponse buscarPorId(
            Long id) {

        Usuario usuario =
                obtenerUsuarioClinico();

        Seguimiento seguimiento =
                buscarSeguimiento(
                        id
                );

        validarAccesoSeguimiento(
                seguimiento,
                usuario
        );

        return convertirResponse(
                seguimiento
        );
    }

    /* =========================================
       POR PACIENTE
    ========================================= */

    @Transactional(readOnly = true)
    public List<SeguimientoResponse>
    listarPorPaciente(
            Long idPaciente) {

        Usuario usuario =
                obtenerUsuarioClinico();

        return seguimientoRepository
                .findByPacienteIdPaciente(
                        idPaciente
                )
                .stream()

                .filter(
                        seguimiento ->
                                puedeVerSeguimiento(
                                        seguimiento,
                                        usuario
                                )
                )

                .sorted(
                        Comparator
                                .comparing(
                                        Seguimiento::getFecha
                                )
                                .thenComparing(
                                        Seguimiento::getHora,
                                        Comparator.nullsLast(
                                                Comparator.naturalOrder()
                                        )
                                )
                )

                .map(
                        this::convertirResponse
                )

                .toList();
    }

    /* =========================================
       CAMBIAR ESTADO
    ========================================= */

    @Transactional
    public SeguimientoResponse cambiarEstado(
            Long id,
            EstadoSeguimiento estado) {

        Usuario usuario =
                obtenerUsuarioClinico();

        Seguimiento seguimiento =
                buscarSeguimiento(
                        id
                );

        validarAccesoSeguimiento(
                seguimiento,
                usuario
        );

        seguimiento.setEstado(
                estado
        );

        return convertirResponse(
                seguimientoRepository.save(
                        seguimiento
                )
        );
    }

    /* =========================================
       ELIMINAR
    ========================================= */

    @Transactional
    public void eliminarDefinitivamente(
            Long id) {

        Usuario usuario =
                obtenerUsuarioClinico();

        Seguimiento seguimiento =
                buscarSeguimiento(
                        id
                );

        validarAccesoSeguimiento(
                seguimiento,
                usuario
        );

        seguimientoRepository.delete(
                seguimiento
        );

        seguimientoRepository.flush();
    }

    /* =========================================
       SEGURIDAD
    ========================================= */

    private Usuario obtenerUsuarioClinico() {

        Usuario usuario =
                usuarioAutenticadoService
                        .obtenerUsuarioActual();

        if (
                usuario.getRol() !=
                        Rol.ADMINISTRADOR
                &&
                usuario.getRol() !=
                        Rol.MEDICO
        ) {

            throw new AccessDeniedException(
                    "No tienes permisos para acceder a seguimientos"
            );
        }

        return usuario;
    }

    private void validarAccesoConsulta(
            Consulta consulta,
            Usuario usuario) {

        if (
                usuario.getRol() ==
                        Rol.ADMINISTRADOR
        ) {

            return;
        }

        boolean pertenece =
                consulta
                        .getCita()
                        .getMedico()
                        .getUsuario()
                        .getIdUsuario()
                        .equals(
                                usuario.getIdUsuario()
                        );

        if (!pertenece) {

            throw new AccessDeniedException(
                    "No puedes crear seguimiento para una consulta de otro médico"
            );
        }
    }

    private boolean puedeVerSeguimiento(
            Seguimiento seguimiento,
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

            return seguimiento
                    .getMedico()
                    .getUsuario()
                    .getIdUsuario()
                    .equals(
                            usuario.getIdUsuario()
                    );
        }

        return false;
    }

    private void validarAccesoSeguimiento(
            Seguimiento seguimiento,
            Usuario usuario) {

        if (
                !puedeVerSeguimiento(
                        seguimiento,
                        usuario
                )
        ) {

            throw new AccessDeniedException(
                    "No tienes permiso para acceder a este seguimiento"
            );
        }
    }

    /* =========================================
       BUSCAR
    ========================================= */

    private Seguimiento buscarSeguimiento(
            Long id) {

        return seguimientoRepository
                .findById(
                        id
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Seguimiento no encontrado"
                        )
                );
    }

    /* =========================================
       RESPONSE
    ========================================= */

    private SeguimientoResponse convertirResponse(
            Seguimiento seguimiento) {

        Paciente paciente =
                seguimiento.getPaciente();

        Medico medico =
                seguimiento.getMedico();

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

        String codigoSeguimiento =
                String.format(
                        "SEG-%06d",
                        seguimiento.getIdSeguimiento()
                );

        return new SeguimientoResponse(
                seguimiento.getIdSeguimiento(),
                codigoSeguimiento,
                paciente.getIdPaciente(),
                paciente.getCodigoPaciente(),
                nombrePaciente,
                medico.getIdMedico(),
                nombreMedico,
                medico.getEspecialidad(),
                seguimiento.getFecha(),
                seguimiento.getHora(),
                seguimiento.getObservaciones(),
                seguimiento.getEstado()
        );
    }
}