package com.citasmedicas.backend.config;

import com.citasmedicas.backend.entity.Usuario;
import com.citasmedicas.backend.repository.UsuarioRepository;
import com.citasmedicas.backend.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Component
public class JwtAuthenticationFilter
        extends OncePerRequestFilter {

    private final JwtService jwtService;

    private final UsuarioRepository usuarioRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UsuarioRepository usuarioRepository) {

        this.jwtService =
                jwtService;

        this.usuarioRepository =
                usuarioRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authorization =
                request.getHeader(
                        "Authorization"
                );

        /*
         * Si no hay token, dejamos continuar.
         * SecurityConfig decidirá si esa ruta
         * permite usuarios anónimos.
         */
        if (
                authorization == null
                ||
                !authorization.startsWith(
                        "Bearer "
                )
        ) {

            filterChain.doFilter(
                    request,
                    response
            );

            return;
        }

        String token =
                authorization.substring(
                        7
                );

        try {

            if (
                    jwtService.esValido(
                            token
                    )
                    &&
                    SecurityContextHolder
                            .getContext()
                            .getAuthentication()
                            == null
            ) {

                String correo =
                        jwtService
                                .extraerCorreo(
                                        token
                                );

                Optional<Usuario> usuarioOptional =
                        usuarioRepository
                                .findByCorreoIgnoreCase(
                                        correo
                                );

                if (
                        usuarioOptional
                                .isPresent()
                ) {

                    Usuario usuario =
                            usuarioOptional
                                    .get();

                    /*
                     * Un usuario desactivado pierde
                     * acceso inmediatamente aunque
                     * todavía conserve un token.
                     */
                    if (
                            Boolean.TRUE.equals(
                                    usuario.getActivo()
                            )
                    ) {

                        SimpleGrantedAuthority autoridad =
                                new SimpleGrantedAuthority(
                                        "ROLE_"
                                        +
                                        usuario
                                                .getRol()
                                                .name()
                                );

                        UsernamePasswordAuthenticationToken
                                authentication =
                                new UsernamePasswordAuthenticationToken(
                                        usuario.getCorreo(),
                                        null,
                                        List.of(
                                                autoridad
                                        )
                                );

                        authentication.setDetails(
                                new WebAuthenticationDetailsSource()
                                        .buildDetails(
                                                request
                                        )
                        );

                        SecurityContextHolder
                                .getContext()
                                .setAuthentication(
                                        authentication
                                );
                    }
                }
            }

        } catch (Exception error) {

            SecurityContextHolder
                    .clearContext();
        }

        filterChain.doFilter(
                request,
                response
        );
    }
}