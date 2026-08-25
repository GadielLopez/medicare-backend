package com.citasmedicas.backend.service;

import com.citasmedicas.backend.dto.PacienteRequest;
import com.citasmedicas.backend.dto.PacienteResponse;

import com.citasmedicas.backend.entity.Paciente;
import com.citasmedicas.backend.entity.Rol;
import com.citasmedicas.backend.entity.Usuario;

import com.citasmedicas.backend.repository.PacienteRepository;
import com.citasmedicas.backend.repository.UsuarioRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PacienteService {

    private final PacienteRepository pacienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final EliminacionDatosService eliminacionDatosService;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public PacienteService(
            PacienteRepository pacienteRepository,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            EliminacionDatosService eliminacionDatosService,
            UsuarioAutenticadoService usuarioAutenticadoService) {

        this.pacienteRepository =
                pacienteRepository;

        this.usuarioRepository =
                usuarioRepository;

        this.passwordEncoder =
                passwordEncoder;

        this.eliminacionDatosService =
                eliminacionDatosService;

        this.usuarioAutenticadoService =
                usuarioAutenticadoService;
    }

    /* =========================================
       REGISTRAR
    ========================================= */

    @Transactional
    public PacienteResponse registrarPaciente(
            PacienteRequest request) {

        if (
                usuarioRepository
                        .existsByCorreo(
                                request.getCorreo()
                        )
        ) {

            throw new RuntimeException(
                    "Ya existe un usuario con ese correo"
            );
        }

        Usuario usuario =
                new Usuario();

        usuario.setNombre(
                request.getNombre()
        );

        usuario.setApellido(
                request.getApellido()
        );

        usuario.setCorreo(
                request.getCorreo()
        );

        usuario.setTelefono(
                request.getTelefono()
        );

        usuario.setPassword(
                passwordEncoder.encode(
                        request.getCorreo()
                )
        );

        usuario.setRol(
                Rol.PACIENTE
        );

        usuario.setActivo(
                true
        );

        usuario.setPrimerIngreso(
                true
        );

        Usuario usuarioGuardado =
                usuarioRepository.save(
                        usuario
                );

        Paciente paciente =
                new Paciente();

        paciente.setUsuario(
                usuarioGuardado
        );

        paciente.setCodigoPaciente(
                generarCodigoPaciente(
                        usuarioGuardado
                                .getIdUsuario()
                )
        );

        paciente.setFechaNacimiento(
                request.getFechaNacimiento()
        );

        paciente.setDireccion(
                request.getDireccion()
        );

        paciente.setContactoEmergencia(
                request.getContactoEmergencia()
        );

        paciente.setTelefonoEmergencia(
                request.getTelefonoEmergencia()
        );

        Paciente guardado =
                pacienteRepository.save(
                        paciente
                );

        return convertirResponse(
                guardado
        );
    }

    /* =========================================
       LISTAR
    ========================================= */

    @Transactional(readOnly = true)
    public List<PacienteResponse> listarPacientes() {

        return pacienteRepository
                .findAll()
                .stream()
                .map(
                        this::convertirResponse
                )
                .toList();
    }

    /* =========================================
       ACTIVOS
    ========================================= */

    @Transactional(readOnly = true)
    public List<PacienteResponse>
    listarPacientesActivos() {

        return pacienteRepository
                .findAll()
                .stream()
                .filter(
                        paciente ->
                                Boolean.TRUE.equals(
                                        paciente
                                                .getUsuario()
                                                .getActivo()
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
    public PacienteResponse buscarPorId(
            Long id) {

        return convertirResponse(
                buscarPaciente(
                        id
                )
        );
    }

    /* =========================================
       MI PERFIL DE PACIENTE
    ========================================= */

    @Transactional(readOnly = true)
    public PacienteResponse obtenerMiPerfil() {

        Usuario usuario =
                usuarioAutenticadoService
                        .obtenerUsuarioActual();

        if (
                usuario.getRol() !=
                        Rol.PACIENTE
        ) {

            throw new RuntimeException(
                    "El usuario autenticado no es un paciente"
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

        return convertirResponse(
                paciente
        );
    }

    /* =========================================
       ESTADO
    ========================================= */

    @Transactional
    public void cambiarEstado(
            Long id,
            boolean activo) {

        Paciente paciente =
                buscarPaciente(
                        id
                );

        Usuario usuario =
                paciente.getUsuario();

        usuario.setActivo(
                activo
        );

        usuarioRepository.save(
                usuario
        );
    }

    /* =========================================
       ELIMINAR
    ========================================= */

    @Transactional
    public void eliminarDefinitivamente(
            Long id) {

        Paciente paciente =
                buscarPaciente(
                        id
                );

        Usuario usuario =
                paciente.getUsuario();

        eliminacionDatosService
                .eliminarDatosPaciente(
                        paciente
                );

        pacienteRepository.delete(
                paciente
        );

        pacienteRepository.flush();

        usuarioRepository.delete(
                usuario
        );

        usuarioRepository.flush();
    }

    /* =========================================
       BUSCAR ENTITY
    ========================================= */

    private Paciente buscarPaciente(
            Long id) {

        return pacienteRepository
                .findById(
                        id
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Paciente no encontrado"
                        )
                );
    }

    /* =========================================
       CÓDIGO
    ========================================= */

    private String generarCodigoPaciente(
            Long idUsuario) {

        return String.format(
                "PAC-%06d",
                idUsuario
        );
    }

    /* =========================================
       RESPONSE
    ========================================= */

    private PacienteResponse convertirResponse(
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