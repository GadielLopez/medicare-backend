package com.citasmedicas.backend.service;

import com.citasmedicas.backend.entity.Usuario;
import com.citasmedicas.backend.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioAutenticadoService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioAutenticadoService(
            UsuarioRepository usuarioRepository) {

        this.usuarioRepository =
                usuarioRepository;
    }

    @Transactional(readOnly = true)
    public Usuario obtenerUsuarioActual() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (
                authentication == null
                ||
                !authentication.isAuthenticated()
                ||
                authentication.getName() == null
                ||
                authentication.getName().isBlank()
                ||
                "anonymousUser".equals(
                        authentication.getName()
                )
        ) {

            throw new RuntimeException(
                    "No existe una sesión de usuario válida"
            );
        }

        Usuario usuario =
                usuarioRepository
                        .findByCorreoIgnoreCase(
                                authentication.getName()
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Usuario autenticado no encontrado"
                                )
                        );

        if (
                !Boolean.TRUE.equals(
                        usuario.getActivo()
                )
        ) {

            throw new RuntimeException(
                    "El usuario está inactivo"
            );
        }

        return usuario;
    }
}