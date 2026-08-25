package com.citasmedicas.backend.service;

import com.citasmedicas.backend.dto.CitaRequest;
import com.citasmedicas.backend.dto.CitaResponse;

import com.citasmedicas.backend.entity.Cita;
import com.citasmedicas.backend.entity.Clinica;
import com.citasmedicas.backend.entity.EstadoCita;
import com.citasmedicas.backend.entity.Medico;
import com.citasmedicas.backend.entity.Paciente;
import com.citasmedicas.backend.entity.Rol;
import com.citasmedicas.backend.entity.Usuario;

import com.citasmedicas.backend.repository.CitaRepository;
import com.citasmedicas.backend.repository.ClinicaRepository;
import com.citasmedicas.backend.repository.ConsultaRepository;
import com.citasmedicas.backend.repository.MedicoRepository;
import com.citasmedicas.backend.repository.PacienteRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class CitaService {

    /*
     * Cada cita ocupa exactamente
     * una hora de agenda.
     */
    private static final long DURACION_CITA_MINUTOS =
            60;

    private final CitaRepository citaRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;
    private final ClinicaRepository clinicaRepository;
    private final ConsultaRepository consultaRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public CitaService(
            CitaRepository citaRepository,
            PacienteRepository pacienteRepository,
            MedicoRepository medicoRepository,
            ClinicaRepository clinicaRepository,
            ConsultaRepository consultaRepository,
            UsuarioAutenticadoService usuarioAutenticadoService) {

        this.citaRepository =
                citaRepository;

        this.pacienteRepository =
                pacienteRepository;

        this.medicoRepository =
                medicoRepository;

        this.clinicaRepository =
                clinicaRepository;

        this.consultaRepository =
                consultaRepository;

        this.usuarioAutenticadoService =
                usuarioAutenticadoService;
    }

    /* =========================================
       REGISTRAR CITA
    ========================================= */

    @Transactional
    public CitaResponse registrarCita(
            CitaRequest request) {

        validarAdministracionCitas();

        /* =====================================
           VALIDAR FECHA Y HORA
        ====================================== */

        validarFechaHoraFutura(
                request.getFecha(),
                request.getHora()
        );

        /* =====================================
           PACIENTE
        ====================================== */

        Paciente paciente =
                pacienteRepository
                        .findById(
                                request.getIdPaciente()
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Paciente no encontrado"
                                )
                        );

        if (
                !Boolean.TRUE.equals(
                        paciente
                                .getUsuario()
                                .getActivo()
                )
        ) {

            throw new RuntimeException(
                    "El paciente seleccionado está inactivo"
            );
        }

        /* =====================================
           MÉDICO
        ====================================== */

        Medico medico =
                medicoRepository
                        .findById(
                                request.getIdMedico()
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Médico no encontrado"
                                )
                        );

        if (
                !Boolean.TRUE.equals(
                        medico
                                .getUsuario()
                                .getActivo()
                )
        ) {

            throw new RuntimeException(
                    "El médico seleccionado está inactivo"
            );
        }

        /* =====================================
           CLÍNICA
        ====================================== */

        Clinica clinica =
                clinicaRepository
                        .findById(
                                request.getIdClinica()
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Clínica no encontrada"
                                )
                        );

        if (
                !Boolean.TRUE.equals(
                        clinica.getActivo()
                )
        ) {

            throw new RuntimeException(
                    "La clínica seleccionada está inactiva"
            );
        }

        /* =====================================
           MÉDICO DEBE ATENDER EN LA CLÍNICA
        ====================================== */

        boolean medicoTrabajaEnClinica =
                medico
                        .getClinicas()
                        .stream()
                        .anyMatch(
                                item ->
                                        item
                                                .getIdClinica()
                                                .equals(
                                                        clinica
                                                                .getIdClinica()
                                                )
                        );

        if (!medicoTrabajaEnClinica) {

            throw new RuntimeException(
                    "El médico seleccionado no atiende "
                    + "en la clínica seleccionada"
            );
        }

        /* =====================================
           VALIDAR HORA COMPLETA DEL MÉDICO
        ====================================== */

        validarDisponibilidadMedico(
                medico.getIdMedico(),
                request.getFecha(),
                request.getHora()
        );

        /* =====================================
           CREAR CITA
        ====================================== */

        Cita cita =
                new Cita();

        cita.setPaciente(
                paciente
        );

        cita.setMedico(
                medico
        );

        cita.setClinica(
                clinica
        );

        cita.setFecha(
                request.getFecha()
        );

        cita.setHora(
                request.getHora()
        );

        cita.setMotivo(
                request.getMotivo()
        );

        cita.setEstado(
                EstadoCita.PROGRAMADA
        );

        Cita guardada =
                citaRepository.save(
                        cita
                );

        return convertirResponse(
                guardada
        );
    }

    /* =========================================
       VALIDAR QUE NO SEA PASADO
    ========================================= */

    private void validarFechaHoraFutura(
            LocalDate fecha,
            LocalTime hora) {

        if (
                fecha == null
                ||
                hora == null
        ) {

            return;
        }

        LocalDateTime fechaHoraCita =
                LocalDateTime.of(
                        fecha,
                        hora
                );

        LocalDateTime ahora =
                LocalDateTime.now();

        /*
         * Debe ser estrictamente posterior
         * al momento actual.
         */
        if (
                !fechaHoraCita.isAfter(
                        ahora
                )
        ) {

            throw new RuntimeException(
                    "No se puede crear una cita "
                    + "en una fecha u hora que ya pasó"
            );
        }
    }

    /* =========================================
       VALIDAR DISPONIBILIDAD DEL MÉDICO
    ========================================= */

    private void validarDisponibilidadMedico(
            Long idMedico,
            LocalDate fecha,
            LocalTime hora) {

        /*
         * Estos estados todavía ocupan
         * un espacio en la agenda.
         */
        List<EstadoCita> estadosQueOcupanHorario =
                List.of(
                        EstadoCita.PROGRAMADA,
                        EstadoCita.CONFIRMADA
                );

        List<Cita> citasDelDia =
                citaRepository
                        .findByMedicoIdMedicoAndFecha(
                                idMedico,
                                fecha
                        );

        LocalDateTime inicioNueva =
                LocalDateTime.of(
                        fecha,
                        hora
                );

        LocalDateTime finNueva =
                inicioNueva.plusMinutes(
                        DURACION_CITA_MINUTOS
                );

        boolean existeChoque =
                citasDelDia
                        .stream()

                        /*
                         * Las canceladas,
                         * atendidas o no asistidas
                         * ya no bloquean agenda.
                         */
                        .filter(
                                cita ->
                                        estadosQueOcupanHorario
                                                .contains(
                                                        cita.getEstado()
                                                )
                        )

                        .anyMatch(
                                citaExistente -> {

                                    LocalDateTime inicioExistente =
                                            LocalDateTime.of(
                                                    citaExistente
                                                            .getFecha(),
                                                    citaExistente
                                                            .getHora()
                                            );

                                    LocalDateTime finExistente =
                                            inicioExistente
                                                    .plusMinutes(
                                                            DURACION_CITA_MINUTOS
                                                    );

                                    /*
                                     * Dos intervalos se cruzan si:
                                     *
                                     * inicioNueva < finExistente
                                     *
                                     * Y
                                     *
                                     * finNueva > inicioExistente
                                     */

                                    return inicioNueva
                                            .isBefore(
                                                    finExistente
                                            )
                                            &&
                                            finNueva
                                                    .isAfter(
                                                            inicioExistente
                                                    );
                                }
                        );

        if (existeChoque) {

            LocalTime horaFinal =
                    hora.plusMinutes(
                            DURACION_CITA_MINUTOS
                    );

            throw new RuntimeException(
                    "El médico ya tiene ocupado un horario "
                    + "que se cruza con la cita solicitada. "
                    + "Cada cita reserva 60 minutos completos."
            );
        }
    }

    /* =========================================
       LISTAR CITAS SEGÚN ROL
    ========================================= */

    @Transactional(readOnly = true)
    public List<CitaResponse> listarCitas() {

        Usuario usuario =
                usuarioAutenticadoService
                        .obtenerUsuarioActual();

        return citaRepository
                .findAll()
                .stream()
                .filter(
                        cita ->
                                puedeVerCita(
                                        cita,
                                        usuario
                                )
                )
                .map(
                        this::convertirResponse
                )
                .toList();
    }

    /* =========================================
       MIS CITAS
    ========================================= */

    @Transactional(readOnly = true)
    public List<CitaResponse> listarMisCitas() {

        Usuario usuario =
                usuarioAutenticadoService
                        .obtenerUsuarioActual();

        /* PACIENTE */

        if (
                usuario.getRol() ==
                        Rol.PACIENTE
        ) {

            Paciente paciente =
                    pacienteRepository
                            .findByUsuarioIdUsuario(
                                    usuario.getIdUsuario()
                            )
                            .orElseThrow(() ->
                                    new RuntimeException(
                                            "El usuario no tiene perfil de paciente"
                                    )
                            );

            return citaRepository
                    .findByPacienteIdPaciente(
                            paciente.getIdPaciente()
                    )
                    .stream()
                    .map(
                            this::convertirResponse
                    )
                    .toList();
        }

        /* MÉDICO */

        if (
                usuario.getRol() ==
                        Rol.MEDICO
        ) {

            Medico medico =
                    medicoRepository
                            .findByUsuarioIdUsuario(
                                    usuario.getIdUsuario()
                            )
                            .orElseThrow(() ->
                                    new RuntimeException(
                                            "El usuario no tiene perfil de médico"
                                    )
                            );

            return citaRepository
                    .findByMedicoIdMedico(
                            medico.getIdMedico()
                    )
                    .stream()
                    .map(
                            this::convertirResponse
                    )
                    .toList();
        }

        /*
         * Administrador y recepción
         * trabajan con la agenda completa.
         */

        return citaRepository
                .findAll()
                .stream()
                .map(
                        this::convertirResponse
                )
                .toList();
    }

    /* =========================================
       BUSCAR POR ID
    ========================================= */

    @Transactional(readOnly = true)
    public CitaResponse buscarPorId(
            Long id) {

        Cita cita =
                buscarCita(
                        id
                );

        Usuario usuario =
                usuarioAutenticadoService
                        .obtenerUsuarioActual();

        validarAccesoLectura(
                cita,
                usuario
        );

        return convertirResponse(
                cita
        );
    }

    /* =========================================
       POR FECHA
    ========================================= */

    @Transactional(readOnly = true)
    public List<CitaResponse> listarPorFecha(
            LocalDate fecha) {

        Usuario usuario =
                usuarioAutenticadoService
                        .obtenerUsuarioActual();

        return citaRepository
                .findByFecha(
                        fecha
                )
                .stream()
                .filter(
                        cita ->
                                puedeVerCita(
                                        cita,
                                        usuario
                                )
                )
                .map(
                        this::convertirResponse
                )
                .toList();
    }

    /* =========================================
       POR MÉDICO
    ========================================= */

    @Transactional(readOnly = true)
    public List<CitaResponse> listarPorMedico(
            Long idMedico) {

        Usuario usuario =
                usuarioAutenticadoService
                        .obtenerUsuarioActual();

        return citaRepository
                .findByMedicoIdMedico(
                        idMedico
                )
                .stream()
                .filter(
                        cita ->
                                puedeVerCita(
                                        cita,
                                        usuario
                                )
                )
                .map(
                        this::convertirResponse
                )
                .toList();
    }

    /* =========================================
       POR PACIENTE
    ========================================= */

    @Transactional(readOnly = true)
    public List<CitaResponse> listarPorPaciente(
            Long idPaciente) {

        Usuario usuario =
                usuarioAutenticadoService
                        .obtenerUsuarioActual();

        return citaRepository
                .findByPacienteIdPaciente(
                        idPaciente
                )
                .stream()
                .filter(
                        cita ->
                                puedeVerCita(
                                        cita,
                                        usuario
                                )
                )
                .map(
                        this::convertirResponse
                )
                .toList();
    }

    /* =========================================
       POR ESTADO
    ========================================= */

    @Transactional(readOnly = true)
    public List<CitaResponse> listarPorEstado(
            EstadoCita estado) {

        Usuario usuario =
                usuarioAutenticadoService
                        .obtenerUsuarioActual();

        return citaRepository
                .findByEstado(
                        estado
                )
                .stream()
                .filter(
                        cita ->
                                puedeVerCita(
                                        cita,
                                        usuario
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
    public CitaResponse cambiarEstado(
            Long id,
            EstadoCita nuevoEstado) {

        validarAdministracionCitas();

        Cita cita =
                buscarCita(
                        id
                );

        EstadoCita estadoActual =
                cita.getEstado();

        if (
                estadoActual ==
                        EstadoCita.ATENDIDA
        ) {

            throw new RuntimeException(
                    "Una cita atendida no puede cambiar de estado"
            );
        }

        if (
                estadoActual ==
                        EstadoCita.CANCELADA
        ) {

            throw new RuntimeException(
                    "Una cita cancelada no puede cambiar de estado"
            );
        }

        if (
                estadoActual ==
                        EstadoCita.NO_ASISTIO
        ) {

            throw new RuntimeException(
                    "Una cita marcada como no asistida "
                    + "no puede cambiar de estado"
            );
        }

        if (
                estadoActual ==
                        EstadoCita.PROGRAMADA
        ) {

            if (
                    nuevoEstado !=
                            EstadoCita.CONFIRMADA
                    &&
                    nuevoEstado !=
                            EstadoCita.CANCELADA
            ) {

                throw new RuntimeException(
                        "Una cita programada solo puede "
                        + "confirmarse o cancelarse"
                );
            }
        }

        if (
                estadoActual ==
                        EstadoCita.CONFIRMADA
        ) {

            if (
                    nuevoEstado !=
                            EstadoCita.ATENDIDA
                    &&
                    nuevoEstado !=
                            EstadoCita.CANCELADA
                    &&
                    nuevoEstado !=
                            EstadoCita.NO_ASISTIO
            ) {

                throw new RuntimeException(
                        "Estado de cita no permitido"
                );
            }
        }

        cita.setEstado(
                nuevoEstado
        );

        return convertirResponse(
                citaRepository.save(
                        cita
                )
        );
    }

    /* =========================================
       ELIMINAR
    ========================================= */

    @Transactional
    public void eliminarCita(
            Long id) {

        validarAdministracionCitas();

        Cita cita =
                buscarCita(
                        id
                );

        boolean tieneConsulta =
                consultaRepository
                        .existsByCitaIdCita(
                                id
                        );

        if (tieneConsulta) {

            throw new RuntimeException(
                    "No se puede eliminar esta cita "
                    + "porque ya tiene una consulta médica registrada"
            );
        }

        if (
                cita.getEstado() !=
                        EstadoCita.PROGRAMADA
                &&
                cita.getEstado() !=
                        EstadoCita.CANCELADA
        ) {

            throw new RuntimeException(
                    "Solo se pueden eliminar citas "
                    + "programadas o canceladas "
                    + "que no tengan consulta médica"
            );
        }

        citaRepository.delete(
                cita
        );
    }

    /* =========================================
       PERMISOS DE ADMINISTRACIÓN
    ========================================= */

    private void validarAdministracionCitas() {

        Usuario usuario =
                usuarioAutenticadoService
                        .obtenerUsuarioActual();

        if (
                usuario.getRol() !=
                        Rol.ADMINISTRADOR
                &&
                usuario.getRol() !=
                        Rol.RECEPCIONISTA
        ) {

            throw new RuntimeException(
                    "No tienes permisos para administrar citas"
            );
        }
    }

    /* =========================================
       VER UNA CITA
    ========================================= */

    private boolean puedeVerCita(
            Cita cita,
            Usuario usuario) {

        if (
                usuario.getRol() ==
                        Rol.ADMINISTRADOR
                ||
                usuario.getRol() ==
                        Rol.RECEPCIONISTA
        ) {

            return true;
        }

        if (
                usuario.getRol() ==
                        Rol.PACIENTE
        ) {

            return cita
                    .getPaciente()
                    .getUsuario()
                    .getIdUsuario()
                    .equals(
                            usuario.getIdUsuario()
                    );
        }

        if (
                usuario.getRol() ==
                        Rol.MEDICO
        ) {

            return cita
                    .getMedico()
                    .getUsuario()
                    .getIdUsuario()
                    .equals(
                            usuario.getIdUsuario()
                    );
        }

        return false;
    }

    private void validarAccesoLectura(
            Cita cita,
            Usuario usuario) {

        if (
                !puedeVerCita(
                        cita,
                        usuario
                )
        ) {

            throw new RuntimeException(
                    "No tienes permiso para consultar esta cita"
            );
        }
    }

    /* =========================================
       BUSCAR ENTITY
    ========================================= */

    private Cita buscarCita(
            Long id) {

        return citaRepository
                .findById(
                        id
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Cita no encontrada"
                        )
                );
    }

    /* =========================================
       CONVERTIR RESPONSE
    ========================================= */

    private CitaResponse convertirResponse(
            Cita cita) {

        Paciente paciente =
                cita.getPaciente();

        Medico medico =
                cita.getMedico();

        Clinica clinica =
                cita.getClinica();

        Usuario usuarioPaciente =
                paciente.getUsuario();

        Usuario usuarioMedico =
                medico.getUsuario();

        String nombrePaciente =
                usuarioPaciente.getNombre()
                +
                " "
                +
                usuarioPaciente.getApellido();

        String nombreMedico =
                usuarioMedico.getNombre()
                +
                " "
                +
                usuarioMedico.getApellido();

        String codigoCita =
                String.format(
                        "CIT-%06d",
                        cita.getIdCita()
                );

        Long idClinica =
                null;

        String nombreClinica =
                null;

        String direccionClinica =
                null;

        String telefonoClinica =
                null;

        if (clinica != null) {

            idClinica =
                    clinica.getIdClinica();

            nombreClinica =
                    clinica.getNombre();

            direccionClinica =
                    clinica.getDireccion();

            telefonoClinica =
                    clinica.getTelefono();
        }

        return new CitaResponse(
                cita.getIdCita(),
                codigoCita,
                paciente.getIdPaciente(),
                paciente.getCodigoPaciente(),
                nombrePaciente,
                medico.getIdMedico(),
                nombreMedico,
                medico.getEspecialidad(),
                idClinica,
                nombreClinica,
                direccionClinica,
                telefonoClinica,
                cita.getFecha(),
                cita.getHora(),
                cita.getMotivo(),
                cita.getEstado()
        );
    }
}