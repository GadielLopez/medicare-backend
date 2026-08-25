package com.citasmedicas.backend.service;

import com.citasmedicas.backend.dto.LoginRequest;
import com.citasmedicas.backend.dto.LoginResponse;
import com.citasmedicas.backend.entity.Usuario;
import com.citasmedicas.backend.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /* =========================================
       INICIO DE SESIÓN
    ========================================= */

    public LoginResponse login(
            LoginRequest request) {

        /*
         * Validación básica.
         */

        if (
                request == null
                ||
                request.getCorreo() == null
                ||
                request.getCorreo().isBlank()
        ) {

            throw new RuntimeException(
                    "El correo es obligatorio"
            );
        }

        if (
                request.getPassword() == null
                ||
                request.getPassword().isBlank()
        ) {

            throw new RuntimeException(
                    "La contraseña es obligatoria"
            );
        }

        /*
         * Limpiamos el correo.
         */

        String correo =
                request
                        .getCorreo()
                        .trim()
                        .toLowerCase();

        /*
         * Buscar usuario.
         *
         * Utilizamos findByCorreo porque este
         * método ya existe en tu repository.
         */

        Usuario usuario =
                usuarioRepository
                        .findByCorreo(
                                correo
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Correo o contraseña incorrectos"
                                )
                        );

        /*
         * Comprobar si la cuenta está activa.
         */

        if (
                !Boolean.TRUE.equals(
                        usuario.getActivo()
                )
        ) {

            throw new RuntimeException(
                    "El usuario está inactivo"
            );
        }

        /*
         * Verificar contraseña BCrypt.
         */

        boolean passwordCorrecta =
                passwordEncoder.matches(
                        request.getPassword(),
                        usuario.getPassword()
                );

        if (!passwordCorrecta) {

            throw new RuntimeException(
                    "Correo o contraseña incorrectos"
            );
        }

        /*
         * Mensaje dependiendo de si es
         * primer ingreso.
         */

        String mensaje;

        if (
                Boolean.TRUE.equals(
                        usuario.getPrimerIngreso()
                )
        ) {

            mensaje =
                    "Inicio de sesión correcto. "
                    + "Debe cambiar su contraseña.";

        } else {

            mensaje =
                    "Inicio de sesión correcto.";
        }

        /*
         * Generar token JWT.
         */

        String token =
                jwtService.generarToken(
                        usuario
                );

        /*
         * Respuesta del login.
         */

        return new LoginResponse(
                mensaje,
                usuario.getIdUsuario(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getCorreo(),
                usuario.getRol(),
                usuario.getPrimerIngreso(),
                token
        );
    }
}