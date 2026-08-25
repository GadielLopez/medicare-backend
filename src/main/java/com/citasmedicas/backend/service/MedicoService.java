package com.citasmedicas.backend.service;

import com.citasmedicas.backend.dto.MedicoRequest;
import com.citasmedicas.backend.dto.MedicoResponse;
import com.citasmedicas.backend.entity.Clinica;
import com.citasmedicas.backend.entity.Medico;
import com.citasmedicas.backend.entity.Rol;
import com.citasmedicas.backend.entity.Usuario;
import com.citasmedicas.backend.repository.ClinicaRepository;
import com.citasmedicas.backend.repository.MedicoRepository;
import com.citasmedicas.backend.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MedicoService {

    private final MedicoRepository medicoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ClinicaRepository clinicaRepository;
    private final PasswordEncoder passwordEncoder;
    private final EliminacionDatosService eliminacionDatosService;

    public MedicoService(
            MedicoRepository medicoRepository,
            UsuarioRepository usuarioRepository,
            ClinicaRepository clinicaRepository,
            PasswordEncoder passwordEncoder,
            EliminacionDatosService eliminacionDatosService) {

        this.medicoRepository = medicoRepository;
        this.usuarioRepository = usuarioRepository;
        this.clinicaRepository = clinicaRepository;
        this.passwordEncoder = passwordEncoder;
        this.eliminacionDatosService = eliminacionDatosService;
    }

    @Transactional
    public MedicoResponse registrarMedico(
            MedicoRequest request) {

        if (usuarioRepository.existsByCorreo(
                request.getCorreo())) {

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
                Rol.MEDICO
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

        Medico medico =
                new Medico();

        medico.setUsuario(
                usuarioGuardado
        );

        medico.setEspecialidad(
                request.getEspecialidad()
        );

        medico.setNumeroColegiado(
                request.getNumeroColegiado()
        );

        Medico guardado =
                medicoRepository.save(
                        medico
                );

        return convertirResponse(
                guardado
        );
    }

    public List<MedicoResponse> listarMedicos() {

        return medicoRepository
                .findAll()
                .stream()
                .map(this::convertirResponse)
                .toList();
    }

    public List<MedicoResponse> listarMedicosActivos() {

        return medicoRepository
                .findAll()
                .stream()
                .filter(
                        medico ->
                                Boolean.TRUE.equals(
                                        medico
                                                .getUsuario()
                                                .getActivo()
                                )
                )
                .map(this::convertirResponse)
                .toList();
    }

    public MedicoResponse buscarPorId(
            Long id) {

        return convertirResponse(
                buscarMedico(id)
        );
    }

    @Transactional
    public void asignarClinica(
            Long idMedico,
            Long idClinica) {

        Medico medico =
                buscarMedico(
                        idMedico
                );

        Clinica clinica =
                clinicaRepository
                        .findById(idClinica)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Clínica no encontrada"
                                )
                        );

        medico.getClinicas()
                .add(clinica);

        medicoRepository.save(
                medico
        );
    }

    @Transactional
    public void quitarClinica(
            Long idMedico,
            Long idClinica) {

        Medico medico =
                buscarMedico(
                        idMedico
                );

        medico.getClinicas()
                .removeIf(
                        clinica ->
                                clinica.getIdClinica()
                                        .equals(
                                                idClinica
                                        )
                );

        medicoRepository.save(
                medico
        );
    }

    public List<Clinica> listarClinicasDelMedico(
            Long idMedico) {

        Medico medico =
                buscarMedico(
                        idMedico
                );

        return medico.getClinicas()
                .stream()
                .toList();
    }

    @Transactional
    public void cambiarEstado(
            Long id,
            boolean activo) {

        Medico medico =
                buscarMedico(id);

        Usuario usuario =
                medico.getUsuario();

        usuario.setActivo(
                activo
        );

        usuarioRepository.save(
                usuario
        );
    }

    /* =========================================
       ELIMINACIÓN DEFINITIVA
    ========================================= */

    @Transactional
    public void eliminarDefinitivamente(
            Long id) {

        Medico medico =
                buscarMedico(id);

        Usuario usuario =
                medico.getUsuario();

        eliminacionDatosService
                .eliminarDatosMedico(
                        medico
                );

        medicoRepository.delete(
                medico
        );

        medicoRepository.flush();

        usuarioRepository.delete(
                usuario
        );

        usuarioRepository.flush();
    }

    private Medico buscarMedico(
            Long id) {

        return medicoRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Médico no encontrado"
                        )
                );
    }

    private MedicoResponse convertirResponse(
            Medico medico) {

        Usuario usuario =
                medico.getUsuario();

        return new MedicoResponse(
                medico.getIdMedico(),
                usuario.getIdUsuario(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getCorreo(),
                usuario.getTelefono(),
                medico.getEspecialidad(),
                medico.getNumeroColegiado(),
                usuario.getActivo()
        );
    }
}