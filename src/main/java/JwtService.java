package com.citasmedicas.backend.service;

import com.citasmedicas.backend.entity.Usuario;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class JwtService {

    /* =========================================
       CONFIGURACIÓN
    ========================================= */

    /*
     * Clave utilizada para firmar los tokens.
     *
     * Para este proyecto académico puede
     * mantenerse aquí.
     *
     * En producción normalmente se guardaría
     * como variable de entorno.
     */
    private static final String SECRET =
            "MediCare-Proyecto2-Seguridad-2026-Clave-Local-987654321";

    /*
     * Duración de la sesión:
     * 8 horas.
     */
    private static final long EXPIRACION_SEGUNDOS =
            8 * 60 * 60;

    /* =========================================
       GENERAR TOKEN
    ========================================= */

    public String generarToken(
            Usuario usuario) {

        if (usuario == null) {

            throw new RuntimeException(
                    "No se puede generar un token sin usuario"
            );
        }

        if (usuario.getCorreo() == null) {

            throw new RuntimeException(
                    "El usuario no tiene correo registrado"
            );
        }

        if (usuario.getRol() == null) {

            throw new RuntimeException(
                    "El usuario no tiene rol registrado"
            );
        }

        long ahora =
                Instant.now()
                        .getEpochSecond();

        long expiracion =
                ahora
                +
                EXPIRACION_SEGUNDOS;

        /* =====================================
           HEADER JWT
        ====================================== */

        String headerJson =
                """
                {
                    "alg":"HS256",
                    "typ":"JWT"
                }
                """;

        /* =====================================
           PAYLOAD JWT
        ====================================== */

        String payloadJson =
                "{"
                +
                "\"sub\":\""
                +
                escaparJson(
                        usuario.getCorreo()
                )
                +
                "\","
                +
                "\"idUsuario\":"
                +
                usuario.getIdUsuario()
                +
                ","
                +
                "\"rol\":\""
                +
                escaparJson(
                        usuario
                                .getRol()
                                .name()
                )
                +
                "\","
                +
                "\"iat\":"
                +
                ahora
                +
                ","
                +
                "\"exp\":"
                +
                expiracion
                +
                "}";

        /* =====================================
           CODIFICAR
        ====================================== */

        String headerCodificado =
                codificarTexto(
                        headerJson
                );

        String payloadCodificado =
                codificarTexto(
                        payloadJson
                );

        String contenido =
                headerCodificado
                +
                "."
                +
                payloadCodificado;

        /* =====================================
           FIRMAR
        ====================================== */

        String firma =
                firmar(
                        contenido
                );

        return contenido
                +
                "."
                +
                firma;
    }

    /* =========================================
       VALIDAR TOKEN
    ========================================= */

    public boolean esValido(
            String token) {

        try {

            if (
                    token == null
                    ||
                    token.isBlank()
            ) {

                return false;
            }

            String[] partes =
                    token.split(
                            "\\."
                    );

            /*
             * JWT:
             *
             * HEADER.PAYLOAD.FIRMA
             */
            if (
                    partes.length !=
                            3
            ) {

                return false;
            }

            /* =================================
               VALIDAR FIRMA
            ================================= */

            String contenido =
                    partes[0]
                    +
                    "."
                    +
                    partes[1];

            String firmaEsperada =
                    firmar(
                            contenido
                    );

            boolean firmaCorrecta =
                    MessageDigest.isEqual(
                            firmaEsperada
                                    .getBytes(
                                            StandardCharsets.UTF_8
                                    ),
                            partes[2]
                                    .getBytes(
                                            StandardCharsets.UTF_8
                                    )
                    );

            if (!firmaCorrecta) {

                return false;
            }

            /* =================================
               VALIDAR EXPIRACIÓN
            ================================= */

            String payload =
                    obtenerPayload(
                            token
                    );

            Long expiracion =
                    extraerNumero(
                            payload,
                            "exp"
                    );

            if (expiracion == null) {

                return false;
            }

            long ahora =
                    Instant.now()
                            .getEpochSecond();

            return expiracion >
                    ahora;

        } catch (Exception error) {

            return false;
        }
    }

    /* =========================================
       EXTRAER CORREO
    ========================================= */

    public String extraerCorreo(
            String token) {

        validarAntesDeLeer(
                token
        );

        String payload =
                obtenerPayload(
                        token
                );

        String correo =
                extraerTexto(
                        payload,
                        "sub"
                );

        if (
                correo == null
                ||
                correo.isBlank()
        ) {

            throw new RuntimeException(
                    "El token no contiene un correo válido"
            );
        }

        return correo;
    }

    /* =========================================
       EXTRAER ID USUARIO
    ========================================= */

    public Long extraerIdUsuario(
            String token) {

        validarAntesDeLeer(
                token
        );

        String payload =
                obtenerPayload(
                        token
                );

        Long idUsuario =
                extraerNumero(
                        payload,
                        "idUsuario"
                );

        if (idUsuario == null) {

            throw new RuntimeException(
                    "El token no contiene un ID de usuario válido"
            );
        }

        return idUsuario;
    }

    /* =========================================
       EXTRAER ROL
    ========================================= */

    public String extraerRol(
            String token) {

        validarAntesDeLeer(
                token
        );

        String payload =
                obtenerPayload(
                        token
                );

        String rol =
                extraerTexto(
                        payload,
                        "rol"
                );

        if (
                rol == null
                ||
                rol.isBlank()
        ) {

            throw new RuntimeException(
                    "El token no contiene un rol válido"
            );
        }

        return rol;
    }

    /* =========================================
       VALIDAR ANTES DE LEER
    ========================================= */

    private void validarAntesDeLeer(
            String token) {

        if (!esValido(token)) {

            throw new RuntimeException(
                    "Token inválido o expirado"
            );
        }
    }

    /* =========================================
       OBTENER PAYLOAD
    ========================================= */

    private String obtenerPayload(
            String token) {

        try {

            String[] partes =
                    token.split(
                            "\\."
                    );

            if (
                    partes.length !=
                            3
            ) {

                throw new RuntimeException(
                        "Formato de token inválido"
                );
            }

            byte[] contenido =
                    Base64
                            .getUrlDecoder()
                            .decode(
                                    partes[1]
                            );

            return new String(
                    contenido,
                    StandardCharsets.UTF_8
            );

        } catch (Exception error) {

            throw new RuntimeException(
                    "No se pudo leer el token"
            );
        }
    }

    /* =========================================
       EXTRAER TEXTO DEL JSON
    ========================================= */

    private String extraerTexto(
            String json,
            String propiedad) {

        String expresion =
                "\""
                +
                Pattern.quote(
                        propiedad
                )
                +
                "\"\\s*:\\s*\"((?:\\\\.|[^\"])*)\"";

        Pattern pattern =
                Pattern.compile(
                        expresion
                );

        Matcher matcher =
                pattern.matcher(
                        json
                );

        if (!matcher.find()) {

            return null;
        }

        return desescaparJson(
                matcher.group(1)
        );
    }

    /* =========================================
       EXTRAER NÚMERO DEL JSON
    ========================================= */

    private Long extraerNumero(
            String json,
            String propiedad) {

        String expresion =
                "\""
                +
                Pattern.quote(
                        propiedad
                )
                +
                "\"\\s*:\\s*(\\d+)";

        Pattern pattern =
                Pattern.compile(
                        expresion
                );

        Matcher matcher =
                pattern.matcher(
                        json
                );

        if (!matcher.find()) {

            return null;
        }

        try {

            return Long.parseLong(
                    matcher.group(1)
            );

        } catch (
                NumberFormatException error
        ) {

            return null;
        }
    }

    /* =========================================
       CODIFICAR BASE64 URL
    ========================================= */

    private String codificarTexto(
            String contenido) {

        return Base64
                .getUrlEncoder()
                .withoutPadding()
                .encodeToString(
                        contenido.getBytes(
                                StandardCharsets.UTF_8
                        )
                );
    }

    /* =========================================
       FIRMAR CON HMAC SHA-256
    ========================================= */

    private String firmar(
            String contenido) {

        try {

            Mac mac =
                    Mac.getInstance(
                            "HmacSHA256"
                    );

            SecretKeySpec clave =
                    new SecretKeySpec(
                            SECRET.getBytes(
                                    StandardCharsets.UTF_8
                            ),
                            "HmacSHA256"
                    );

            mac.init(
                    clave
            );

            byte[] resultado =
                    mac.doFinal(
                            contenido.getBytes(
                                    StandardCharsets.UTF_8
                            )
                    );

            return Base64
                    .getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(
                            resultado
                    );

        } catch (Exception error) {

            throw new RuntimeException(
                    "No se pudo firmar el token",
                    error
            );
        }
    }

    /* =========================================
       ESCAPAR TEXTO JSON
    ========================================= */

    private String escaparJson(
            String texto) {

        if (texto == null) {

            return "";
        }

        return texto
                .replace(
                        "\\",
                        "\\\\"
                )
                .replace(
                        "\"",
                        "\\\""
                )
                .replace(
                        "\n",
                        "\\n"
                )
                .replace(
                        "\r",
                        "\\r"
                )
                .replace(
                        "\t",
                        "\\t"
                );
    }

    /* =========================================
       DESESCAPAR TEXTO JSON
    ========================================= */

    private String desescaparJson(
            String texto) {

        if (texto == null) {

            return null;
        }

        return texto
                .replace(
                        "\\\"",
                        "\""
                )
                .replace(
                        "\\n",
                        "\n"
                )
                .replace(
                        "\\r",
                        "\r"
                )
                .replace(
                        "\\t",
                        "\t"
                )
                .replace(
                        "\\\\",
                        "\\"
                );
    }
}