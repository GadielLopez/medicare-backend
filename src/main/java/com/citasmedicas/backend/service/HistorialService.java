package com.citasmedicas.backend.service;

import com.citasmedicas.backend.dto.HistorialConsultaResponse;
import com.citasmedicas.backend.dto.HistorialMedicamentoResponse;
import com.citasmedicas.backend.dto.HistorialResponse;
import com.citasmedicas.backend.dto.HistorialSeguimientoResponse;
import com.citasmedicas.backend.dto.PacienteResponse;

import com.citasmedicas.backend.entity.Cita;
import com.citasmedicas.backend.entity.Clinica;
import com.citasmedicas.backend.entity.Consulta;
import com.citasmedicas.backend.entity.Medico;
import com.citasmedicas.backend.entity.Paciente;
import com.citasmedicas.backend.entity.Rol;
import com.citasmedicas.backend.entity.Seguimiento;
import com.citasmedicas.backend.entity.Usuario;

import com.citasmedicas.backend.repository.ConsultaRepository;
import com.citasmedicas.backend.repository.DetalleRecetaRepository;
import com.citasmedicas.backend.repository.PacienteRepository;
import com.citasmedicas.backend.repository.RecetaRepository;
import com.citasmedicas.backend.repository.SeguimientoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class HistorialService {

    private final PacienteRepository pacienteRepository;
    private final ConsultaRepository consultaRepository;
    private final RecetaRepository recetaRepository;
    private final DetalleRecetaRepository detalleRecetaRepository;
    private final SeguimientoRepository seguimientoRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public HistorialService(
            PacienteRepository pacienteRepository,
            ConsultaRepository consultaRepository,
            RecetaRepository recetaRepository,
            DetalleRecetaRepository detalleRecetaRepository,
            SeguimientoRepository seguimientoRepository,
            UsuarioAutenticadoService usuarioAutenticadoService) {

        this.pacienteRepository =
                pacienteRepository;

        this.consultaRepository =
                consultaRepository;

        this.recetaRepository =
                recetaRepository;

        this.detalleRecetaRepository =
                detalleRecetaRepository;

        this.seguimientoRepository =
                seguimientoRepository;

        this.usuarioAutenticadoService =
                usuarioAutenticadoService;
    }

    /* =========================================
       MI HISTORIAL
       SOLO PACIENTE
    ========================================= */

    @Transactional(readOnly = true)
    public HistorialResponse obtenerMiHistorial() {

        Usuario usuario =
                usuarioAutenticadoService
                        .obtenerUsuarioActual();

        if (
                usuario.getRol() !=
                        Rol.PACIENTE
        ) {

            throw new RuntimeException(
                    "Este recurso corresponde únicamente a pacientes"
            );
        }

        Paciente paciente =
                pacienteRepository
                        .findByUsuarioIdUsuario(
                                usuario.getIdUsuario()
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "No se encontró el perfil del paciente"
                                )
                        );

        return construirHistorial(
                paciente
        );
    }

    /* =========================================
       PACIENTES ATENDIDOS POR EL MÉDICO ACTUAL
    ========================================= */

    @Transactional(readOnly = true)
    public List<PacienteResponse>
    listarMisPacientesAtendidos() {

        Usuario usuario =
                usuarioAutenticadoService
                        .obtenerUsuarioActual();

        if (
                usuario.getRol() !=
                        Rol.MEDICO
        ) {

            throw new RuntimeException(
                    "Este recurso corresponde únicamente a médicos"
            );
        }

        /*
         * Tomamos solamente consultas que hayan
         * sido atendidas por el médico autenticado.
         *
         * Después eliminamos pacientes duplicados.
         */

        List<Paciente> pacientes =
                consultaRepository
                        .findAll()
                        .stream()

                        .filter(
                                consulta ->
                                        consulta
                                                .getCita()
                                                .getMedico()
                                                .getUsuario()
                                                .getIdUsuario()
                                                .equals(
                                                        usuario
                                                                .getIdUsuario()
                                                )
                        )

                        .map(
                                consulta ->
                                        consulta
                                                .getCita()
                                                .getPaciente()
                        )

                        .collect(
                                Collectors
                                        .toMap(
                                                Paciente::getIdPaciente,
                                                paciente -> paciente,
                                                (
                                                        primero,
                                                        repetido
                                                ) ->
                                                        primero,
                                                LinkedHashMap::new
                                        )
                        )

                        .values()
                        .stream()
                        .toList();

        return pacientes
                .stream()
                .map(
                        this::convertirPacienteResponse
                )
                .toList();
    }

    /* =========================================
       HISTORIAL POR PACIENTE
    ========================================= */

    @Transactional(readOnly = true)
    public HistorialResponse obtenerHistorial(
            Long idPaciente) {

        Paciente paciente =
                pacienteRepository
                        .findById(
                                idPaciente
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Paciente no encontrado"
                                )
                        );

        validarAccesoHistorial(
                paciente
        );

        return construirHistorial(
                paciente
        );
    }

    /* =========================================
       CONSTRUIR EXPEDIENTE
    ========================================= */

    private HistorialResponse construirHistorial(
            Paciente paciente) {

        Long idPaciente =
                paciente.getIdPaciente();

        Usuario usuario =
                paciente.getUsuario();

        List<HistorialConsultaResponse> consultas =
                consultaRepository
                        .findAll()
                        .stream()

                        .filter(
                                consulta ->
                                        consulta
                                                .getCita()
                                                .getPaciente()
                                                .getIdPaciente()
                                                .equals(
                                                        idPaciente
                                                )
                        )

                        .map(
                                this::convertirConsulta
                        )

                        .toList();

        List<HistorialSeguimientoResponse> seguimientos =
                seguimientoRepository
                        .findByPacienteIdPaciente(
                                idPaciente
                        )
                        .stream()

                        .map(
                                this::convertirSeguimiento
                        )

                        .toList();

        String nombrePaciente =
                usuario.getNombre()
                +
                " "
                +
                usuario.getApellido();

        return new HistorialResponse(
                paciente.getIdPaciente(),
                paciente.getCodigoPaciente(),
                nombrePaciente,
                usuario.getCorreo(),
                usuario.getTelefono(),
                paciente.getFechaNacimiento(),
                consultas,
                seguimientos
        );
    }

    /* =========================================
       VALIDAR ACCESO AL EXPEDIENTE
    ========================================= */

    private void validarAccesoHistorial(
            Paciente paciente) {

        Usuario usuarioActual =
                usuarioAutenticadoService
                        .obtenerUsuarioActual();

        /* =====================================
           ADMINISTRADOR
        ====================================== */

        if (
                usuarioActual.getRol() ==
                        Rol.ADMINISTRADOR
        ) {

            return;
        }

        /* =====================================
           RECEPCIONISTA
        ====================================== */

        if (
                usuarioActual.getRol() ==
                        Rol.RECEPCIONISTA
        ) {

            return;
        }

        /* =====================================
           PACIENTE
           SOLO SU HISTORIAL
        ====================================== */

        if (
                usuarioActual.getRol() ==
                        Rol.PACIENTE
        ) {

            boolean esElMismoPaciente =
                    paciente
                            .getUsuario()
                            .getIdUsuario()
                            .equals(
                                    usuarioActual
                                            .getIdUsuario()
                            );

            if (!esElMismoPaciente) {

                throw new RuntimeException(
                        "No tienes permiso para consultar "
                        + "el historial de otro paciente"
                );
            }

            return;
        }

        /* =====================================
           MÉDICO
           SOLO PACIENTES QUE HA ATENDIDO
        ====================================== */

        if (
                usuarioActual.getRol() ==
                        Rol.MEDICO
        ) {

            boolean haAtendidoPaciente =
                    consultaRepository
                            .findAll()
                            .stream()

                            .anyMatch(
                                    consulta ->

                                            consulta
                                                    .getCita()
                                                    .getMedico()
                                                    .getUsuario()
                                                    .getIdUsuario()
                                                    .equals(
                                                            usuarioActual
                                                                    .getIdUsuario()
                                                    )

                                            &&

                                            consulta
                                                    .getCita()
                                                    .getPaciente()
                                                    .getIdPaciente()
                                                    .equals(
                                                            paciente
                                                                    .getIdPaciente()
                                                    )
                            );

            if (!haAtendidoPaciente) {

                throw new RuntimeException(
                        "No tienes permiso para consultar "
                        + "el historial de este paciente"
                );
            }

            return;
        }

        throw new RuntimeException(
                "No tienes permiso para consultar este historial"
        );
    }

    /* =========================================
       CONVERTIR CONSULTA
    ========================================= */

    private HistorialConsultaResponse
    convertirConsulta(
            Consulta consulta) {

        Cita cita =
                consulta.getCita();

        Medico medico =
                cita.getMedico();

        Clinica clinica =
                cita.getClinica();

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

        List<HistorialMedicamentoResponse> medicamentos =
                obtenerMedicamentos(
                        consulta
                );

        String nombreClinica =
                null;

        String direccionClinica =
                null;

        if (
                clinica != null
        ) {

            nombreClinica =
                    clinica.getNombre();

            direccionClinica =
                    clinica.getDireccion();
        }

        return new HistorialConsultaResponse(
                consulta.getIdConsulta(),
                cita.getIdCita(),
                codigoCita,
                cita.getFecha(),
                cita.getHora(),
                nombreMedico,
                medico.getEspecialidad(),
                nombreClinica,
                direccionClinica,
                consulta.getDiagnostico(),
                consulta.getObservaciones(),
                consulta.getFechaConsulta(),
                medicamentos
        );
    }

    /* =========================================
       MEDICAMENTOS DE LA CONSULTA
    ========================================= */

    private List<HistorialMedicamentoResponse>
    obtenerMedicamentos(
            Consulta consulta) {

        return recetaRepository
                .findByConsultaIdConsulta(
                        consulta.getIdConsulta()
                )
                .stream()

                .flatMap(
                        receta ->
                                detalleRecetaRepository
                                        .findByRecetaIdReceta(
                                                receta.getIdReceta()
                                        )
                                        .stream()
                )

                .map(
                        detalle ->
                                new HistorialMedicamentoResponse(
                                        detalle
                                                .getMedicamento()
                                                .getNombre(),

                                        detalle
                                                .getMedicamento()
                                                .getUnidadMedida(),

                                        detalle.getDosis(),

                                        detalle.getFrecuencia(),

                                        detalle.getDuracion(),

                                        detalle.getCantidad()
                                )
                )

                .toList();
    }

    /* =========================================
       SEGUIMIENTO
    ========================================= */

    private HistorialSeguimientoResponse
    convertirSeguimiento(
            Seguimiento seguimiento) {

        String medico =
                seguimiento
                        .getMedico()
                        .getUsuario()
                        .getNombre()
                +
                " "
                +
                seguimiento
                        .getMedico()
                        .getUsuario()
                        .getApellido();

        return new HistorialSeguimientoResponse(
                seguimiento.getIdSeguimiento(),
                medico,
                seguimiento.getFecha(),
                seguimiento.getHora(),
                seguimiento.getObservaciones(),
                seguimiento.getEstado()
        );
    }

    /* =========================================
       PACIENTE RESPONSE
    ========================================= */

    private PacienteResponse
    convertirPacienteResponse(
            Paciente paciente) {

        Usuario usuario =
                paciente.getUsuario();

        return new PacienteResponse(
                paciente.getIdPaciente(),
                paciente.getCodigoPaciente(),
                usuario.getIdUsuario(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getCorreo(),
                usuario.getTelefono(),
                paciente.getFechaNacimiento(),
                paciente.getDireccion(),
                paciente.getContactoEmergencia(),
                paciente.getTelefonoEmergencia(),
                usuario.getActivo()
        );
    }
}