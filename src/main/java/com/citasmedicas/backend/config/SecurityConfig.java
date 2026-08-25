package com.citasmedicas.backend.config;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter) {

        this.jwtAuthenticationFilter =
                jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http)
            throws Exception {

        http

                /* =================================
                   CSRF
                ================================= */

                .csrf(
                        csrf ->
                                csrf.disable()
                )

                /* =================================
                   CORS
                ================================= */

                .cors(
                        cors ->
                                cors.configurationSource(
                                        corsConfigurationSource()
                                )
                )

                /* =================================
                   JWT / SIN SESIÓN SERVIDOR
                ================================= */

                .sessionManagement(
                        session ->
                                session.sessionCreationPolicy(
                                        SessionCreationPolicy.STATELESS
                                )
                )

                .formLogin(
                        form ->
                                form.disable()
                )

                .httpBasic(
                        basic ->
                                basic.disable()
                )

                /* =================================
                   PERMISOS
                ================================= */

                .authorizeHttpRequests(
                        auth -> auth

                                /* =========================
                                   CORS
                                ========================== */

                                .requestMatchers(
                                        HttpMethod.OPTIONS,
                                        "/**"
                                )
                                .permitAll()

                                /* =========================
                                   LOGIN
                                ========================== */

                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/api/auth/login"
                                )
                                .permitAll()

                                /* =========================
                                   CAMBIO DE CONTRASEÑA

                                   Todos los usuarios
                                   autenticados.
                                ========================== */

                                .requestMatchers(
                                        HttpMethod.PUT,
                                        "/api/usuarios/*/password"
                                )
                                .authenticated()

                                /* =========================
                                   USUARIOS

                                   Solo ADMIN.
                                ========================== */

                                .requestMatchers(
                                        "/api/usuarios/**"
                                )
                                .hasRole(
                                        "ADMINISTRADOR"
                                )

                                /* =========================
                                   REPORTES

                                   ADMIN + RECEPCIÓN.
                                ========================== */

                                .requestMatchers(
                                        "/api/reportes/**"
                                )
                                .hasAnyRole(
                                        "ADMINISTRADOR",
                                        "RECEPCIONISTA"
                                )

                                /* =========================
                                   PACIENTE:
                                   MI PERFIL
                                ========================== */

                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/pacientes/mi-perfil"
                                )
                                .hasRole(
                                        "PACIENTE"
                                )

                                /* =========================
                                   PACIENTES

                                   Administración operativa.
                                ========================== */

                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/pacientes/**"
                                )
                                .hasAnyRole(
                                        "ADMINISTRADOR",
                                        "RECEPCIONISTA"
                                )

                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/api/pacientes/**"
                                )
                                .hasAnyRole(
                                        "ADMINISTRADOR",
                                        "RECEPCIONISTA"
                                )

                                .requestMatchers(
                                        HttpMethod.PUT,
                                        "/api/pacientes/**"
                                )
                                .hasAnyRole(
                                        "ADMINISTRADOR",
                                        "RECEPCIONISTA"
                                )

                                .requestMatchers(
                                        HttpMethod.DELETE,
                                        "/api/pacientes/**"
                                )
                                .hasAnyRole(
                                        "ADMINISTRADOR",
                                        "RECEPCIONISTA"
                                )

                                /* =========================
                                   MÉDICOS

                                   Administración operativa.
                                ========================== */

                                .requestMatchers(
                                        "/api/medicos/**"
                                )
                                .hasAnyRole(
                                        "ADMINISTRADOR",
                                        "RECEPCIONISTA"
                                )

                                /* =========================
                                   CLÍNICAS
                                ========================== */

                                .requestMatchers(
                                        "/api/clinicas/**"
                                )
                                .hasAnyRole(
                                        "ADMINISTRADOR",
                                        "RECEPCIONISTA"
                                )

                                /* =========================
                                   CITAS - CONSULTAR

                                   Todos los roles pueden
                                   consultar las permitidas.

                                   El Service limita Médico
                                   y Paciente a las propias.
                                ========================== */

                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/citas/**"
                                )
                                .hasAnyRole(
                                        "ADMINISTRADOR",
                                        "RECEPCIONISTA",
                                        "MEDICO",
                                        "PACIENTE"
                                )

                                /* =========================
                                   CITAS - ADMINISTRAR
                                ========================== */

                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/api/citas/**"
                                )
                                .hasAnyRole(
                                        "ADMINISTRADOR",
                                        "RECEPCIONISTA"
                                )

                                .requestMatchers(
                                        HttpMethod.PUT,
                                        "/api/citas/**"
                                )
                                .hasAnyRole(
                                        "ADMINISTRADOR",
                                        "RECEPCIONISTA"
                                )

                                .requestMatchers(
                                        HttpMethod.DELETE,
                                        "/api/citas/**"
                                )
                                .hasAnyRole(
                                        "ADMINISTRADOR",
                                        "RECEPCIONISTA"
                                )

                                /* =========================
                                   MI HISTORIAL

                                   Solo PACIENTE.
                                ========================== */

                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/historial/mi-historial"
                                )
                                .hasRole(
                                        "PACIENTE"
                                )

                                /* =========================
                                   PACIENTES ATENDIDOS

                                   Solo MÉDICO.
                                ========================== */

                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/historial/mis-pacientes-atendidos"
                                )
                                .hasRole(
                                        "MEDICO"
                                )

                                /* =========================
                                   HISTORIAL POR PACIENTE

                                   El HistorialService
                                   verifica además:
                                   - Paciente solo el suyo.
                                   - Médico solo atendidos.
                                ========================== */

                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/historial/paciente/**"
                                )
                                .hasAnyRole(
                                        "ADMINISTRADOR",
                                        "RECEPCIONISTA",
                                        "MEDICO",
                                        "PACIENTE"
                                )

                                /* =========================
                                   CONSULTAS MÉDICAS

                                   ADMIN + MÉDICO.

                                   El Service impide a un
                                   médico tocar consultas
                                   de otro médico.
                                ========================== */

                                .requestMatchers(
                                        "/api/consultas/**"
                                )
                                .hasAnyRole(
                                        "ADMINISTRADOR",
                                        "MEDICO"
                                )

                                /* =========================
                                   RECETAS
                                ========================== */

                                .requestMatchers(
                                        "/api/recetas/**"
                                )
                                .hasAnyRole(
                                        "ADMINISTRADOR",
                                        "MEDICO"
                                )

                                /* =========================
                                   SEGUIMIENTOS
                                ========================== */

                                .requestMatchers(
                                        "/api/seguimientos/**"
                                )
                                .hasAnyRole(
                                        "ADMINISTRADOR",
                                        "MEDICO"
                                )

                                /* =========================
                                   MEDICAMENTOS - CONSULTAR

                                   ADMIN + MÉDICO.
                                ========================== */

                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/medicamentos/**"
                                )
                                .hasAnyRole(
                                        "ADMINISTRADOR",
                                        "MEDICO"
                                )

                                /* =========================
                                   MEDICAMENTOS - MODIFICAR

                                   SOLO ADMIN.
                                ========================== */

                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/api/medicamentos/**"
                                )
                                .hasRole(
                                        "ADMINISTRADOR"
                                )

                                .requestMatchers(
                                        HttpMethod.PUT,
                                        "/api/medicamentos/**"
                                )
                                .hasRole(
                                        "ADMINISTRADOR"
                                )

                                .requestMatchers(
                                        HttpMethod.DELETE,
                                        "/api/medicamentos/**"
                                )
                                .hasRole(
                                        "ADMINISTRADOR"
                                )

                                /* =========================
                                   TODO LO DEMÁS

                                   BLOQUEADO.
                                ========================== */

                                .anyRequest()
                                .denyAll()
                )

                /* =================================
                   ERRORES
                ================================= */

                .exceptionHandling(
                        exceptions -> exceptions

                                /* 401 */

                                .authenticationEntryPoint(
                                        (
                                                request,
                                                response,
                                                exception
                                        ) -> {

                                            response.setStatus(
                                                    HttpServletResponse
                                                            .SC_UNAUTHORIZED
                                            );

                                            response.setContentType(
                                                    "application/json;charset=UTF-8"
                                            );

                                            response
                                                    .getWriter()
                                                    .write(
                                                            """
                                                            {
                                                              "error": "Debes iniciar sesión para acceder a este recurso",
                                                              "status": 401
                                                            }
                                                            """
                                                    );
                                        }
                                )

                                /* 403 */

                                .accessDeniedHandler(
                                        (
                                                request,
                                                response,
                                                exception
                                        ) -> {

                                            response.setStatus(
                                                    HttpServletResponse
                                                            .SC_FORBIDDEN
                                            );

                                            response.setContentType(
                                                    "application/json;charset=UTF-8"
                                            );

                                            response
                                                    .getWriter()
                                                    .write(
                                                            """
                                                            {
                                                              "error": "No tienes permisos para realizar esta acción",
                                                              "status": 403
                                                            }
                                                            """
                                                    );
                                        }
                                )
                )

                /* =================================
                   JWT
                ================================= */

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    /* =========================================
       CORS
    ========================================= */

    @Bean
    public UrlBasedCorsConfigurationSource
    corsConfigurationSource() {

        CorsConfiguration configuration =
                new CorsConfiguration();

        configuration.setAllowedOriginPatterns(
                List.of(
                        "http://localhost:*",
                        "http://127.0.0.1:*"
                )
        );

        configuration.setAllowedMethods(
                List.of(
                        "GET",
                        "POST",
                        "PUT",
                        "DELETE",
                        "OPTIONS"
                )
        );

        configuration.setAllowedHeaders(
                List.of(
                        "Authorization",
                        "Content-Type",
                        "Accept"
                )
        );

        configuration.setAllowCredentials(
                false
        );

        configuration.setMaxAge(
                3600L
        );

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
                "/**",
                configuration
        );

        return source;
    }
}