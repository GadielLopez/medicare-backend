package com.citasmedicas.backend.service;

import com.citasmedicas.backend.dto.CambiarPasswordRequest;
import com.citasmedicas.backend.dto.UsuarioRequest;
import com.citasmedicas.backend.dto.UsuarioResponse;
import com.citasmedicas.backend.entity.Rol;
import com.citasmedicas.backend.entity.Usuario;
import com.citasmedicas.backend.repository.UsuarioRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository =
                usuarioRepository;

        this.passwordEncoder =
                passwordEncoder;
    }

    /* =========================================
       REGISTRAR USUARIO ADMINISTRATIVO
    ========================================= */

    @Transactional
    public UsuarioResponse registrarUsuario(
            UsuarioRequest request) {

        String correo =
                request
                        .getCorreo()
                        .trim()
                        .toLowerCase();

        if (
                usuarioRepository
                        .existsByCorreoIgnoreCase(
                                correo
                        )
        ) {

            throw new RuntimeException(
                    "Ya existe un usuario con ese correo"
            );
        }

        /*
         * Los pacientes y médicos necesitan
         * información adicional en sus propias
         * tablas.
         *
         * Por eso deben crearse desde sus
         * respectivos módulos.
         */

        if (
                request.getRol() ==
                        Rol.PACIENTE
        ) {

            throw new RuntimeException(
                    "Los pacientes deben registrarse desde el módulo Pacientes"
            );
        }

        if (
                request.getRol() ==
                        Rol.MEDICO
        ) {

            throw new RuntimeException(
                    "Los médicos deben registrarse desde el módulo Médicos"
            );
        }

        Usuario usuario =
                new Usuario();

        usuario.setNombre(
                request
                        .getNombre()
                        .trim()
        );

        usuario.setApellido(
                request
                        .getApellido()
                        .trim()
        );

        usuario.setCorreo(
                correo
        );

        usuario.setPassword(
                passwordEncoder.encode(
                        request.getPassword()
                )
        );

        if (
                request.getTelefono() != null
        ) {

            usuario.setTelefono(
                    request
                            .getTelefono()
                            .trim()
            );
        }

        usuario.setRol(
                request.getRol()
        );

        usuario.setActivo(
                true
        );

        usuario.setPrimerIngreso(
                true
        );

        Usuario guardado =
                usuarioRepository.save(
                        usuario
                );

        return convertirResponse(
                guardado
        );
    }

    /* =========================================
       LISTAR
    ========================================= */

    @Transactional(readOnly = true)
    public List<UsuarioResponse>
    listarUsuarios() {

        return usuarioRepository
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
    public UsuarioResponse buscarPorId(
            Long id) {

        return convertirResponse(
                buscarUsuario(
                        id
                )
        );
    }

    /* =========================================
       BUSCAR ENTITY POR CORREO
       Se conserva para otros servicios.
    ========================================= */

    @Transactional(readOnly = true)
    public Usuario buscarEntidadPorCorreo(
            String correo) {

        return usuarioRepository
                .findByCorreoIgnoreCase(
                        correo
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Usuario no encontrado"
                        )
                );
    }

    /* =========================================
       GUARDAR ENTITY

       Se conserva porque otros módulos
       pueden utilizar este método.
    ========================================= */

    @Transactional
    public Usuario guardarUsuario(
            Usuario usuario) {

        usuario.setPassword(
                passwordEncoder.encode(
                        usuario.getPassword()
                )
        );

        return usuarioRepository.save(
                usuario
        );
    }

    /* =========================================
       CAMBIAR ESTADO
    ========================================= */

    @Transactional
    public UsuarioResponse cambiarEstado(
            Long id,
            boolean activo) {

        Usuario usuario =
                buscarUsuario(
                        id
                );

        /*
         * No permitimos dejar el sistema
         * sin administradores activos.
         */

        if (
                !activo
                &&
                usuario.getRol() ==
                        Rol.ADMINISTRADOR
                &&
                Boolean.TRUE.equals(
                        usuario.getActivo()
                )
        ) {

            long administradoresActivos =
                    usuarioRepository
                            .countByRolAndActivoTrue(
                                    Rol.ADMINISTRADOR
                            );

            if (
                    administradoresActivos <=
                            1
            ) {

                throw new RuntimeException(
                        "No puedes desactivar al último administrador activo"
                );
            }
        }

        usuario.setActivo(
                activo
        );

        return convertirResponse(
                usuarioRepository.save(
                        usuario
                )
        );
    }

    /* =========================================
       CAMBIAR PASSWORD
    ========================================= */

    @Transactional
    public void cambiarPassword(
            Long idUsuario,
            CambiarPasswordRequest request) {

        Usuario usuario =
                buscarUsuario(
                        idUsuario
                );

        boolean correcta =
                passwordEncoder.matches(
                        request.getPasswordActual(),
                        usuario.getPassword()
                );

        if (!correcta) {

            throw new RuntimeException(
                    "La contraseña actual es incorrecta"
            );
        }

        if (
                passwordEncoder.matches(
                        request.getNuevaPassword(),
                        usuario.getPassword()
                )
        ) {

            throw new RuntimeException(
                    "La nueva contraseña debe ser diferente"
            );
        }

        usuario.setPassword(
                passwordEncoder.encode(
                        request.getNuevaPassword()
                )
        );

        usuario.setPrimerIngreso(
                false
        );

        usuarioRepository.save(
                usuario
        );
    }

    /* =========================================
       ELIMINAR DEFINITIVAMENTE
    ========================================= */

    @Transactional
    public void eliminarDefinitivamente(
            Long id) {

        Usuario usuario =
                buscarUsuario(
                        id
                );

        if (
                usuario.getRol() ==
                        Rol.ADMINISTRADOR
                &&
                Boolean.TRUE.equals(
                        usuario.getActivo()
                )
        ) {

            long administradoresActivos =
                    usuarioRepository
                            .countByRolAndActivoTrue(
                                    Rol.ADMINISTRADOR
                            );

            if (
                    administradoresActivos <=
                            1
            ) {

                throw new RuntimeException(
                        "No puedes eliminar al último administrador activo"
                );
            }
        }

        try {

            usuarioRepository.delete(
                    usuario
            );

            usuarioRepository.flush();

        } catch (
                DataIntegrityViolationException error
        ) {

            /*
             * Si el usuario pertenece a un
             * paciente, médico u otra entidad
             * con información histórica,
             * evitamos romper las relaciones.
             */

            throw new RuntimeException(
                    "Este usuario tiene información relacionada "
                    + "y no puede eliminarse directamente. "
                    + "Puedes desactivarlo."
            );
        }
    }

    /* =========================================
       BUSCAR ENTITY
    ========================================= */

    private Usuario buscarUsuario(
            Long id) {

        return usuarioRepository
                .findById(
                        id
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Usuario no encontrado"
                        )
                );
    }

    /* =========================================
       RESPONSE
    ========================================= */

    private UsuarioResponse convertirResponse(
            Usuario usuario) {

        return new UsuarioResponse(
                usuario.getIdUsuario(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getCorreo(),
                usuario.getTelefono(),
                usuario.getRol(),
                usuario.getActivo(),
                usuario.getPrimerIngreso()
        );
    }
}