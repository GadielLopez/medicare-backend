package com.citasmedicas.backend.controller;

import com.citasmedicas.backend.dto.CambiarPasswordRequest;
import com.citasmedicas.backend.dto.PasswordResponse;
import com.citasmedicas.backend.dto.UsuarioRequest;
import com.citasmedicas.backend.dto.UsuarioResponse;
import com.citasmedicas.backend.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(
            UsuarioService usuarioService) {

        this.usuarioService =
                usuarioService;
    }

    /* =========================================
       REGISTRAR
    ========================================= */

    @PostMapping
    public ResponseEntity<UsuarioResponse>
    registrarUsuario(
            @Valid
            @RequestBody
            UsuarioRequest request) {

        return ResponseEntity
                .status(
                        HttpStatus.CREATED
                )
                .body(
                        usuarioService
                                .registrarUsuario(
                                        request
                                )
                );
    }

    /* =========================================
       LISTAR
    ========================================= */

    @GetMapping
    public ResponseEntity<List<UsuarioResponse>>
    listarUsuarios() {

        return ResponseEntity.ok(
                usuarioService
                        .listarUsuarios()
        );
    }

    /* =========================================
       BUSCAR
    ========================================= */

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse>
    buscarUsuario(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                usuarioService
                        .buscarPorId(
                                id
                        )
        );
    }

    /* =========================================
       CAMBIAR PASSWORD
    ========================================= */

    @PutMapping("/{id}/password")
    public ResponseEntity<PasswordResponse>
    cambiarPassword(
            @PathVariable Long id,
            @Valid
            @RequestBody
            CambiarPasswordRequest request) {

        usuarioService
                .cambiarPassword(
                        id,
                        request
                );

        return ResponseEntity.ok(
                new PasswordResponse(
                        "Contraseña actualizada correctamente"
                )
        );
    }

    /* =========================================
       ACTIVAR / DESACTIVAR
    ========================================= */

    @PutMapping("/{id}/estado")
    public ResponseEntity<UsuarioResponse>
    cambiarEstado(
            @PathVariable Long id,
            @RequestParam boolean activo) {

        return ResponseEntity.ok(
                usuarioService
                        .cambiarEstado(
                                id,
                                activo
                        )
        );
    }

    /* =========================================
       ELIMINAR DEFINITIVAMENTE
    ========================================= */

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>>
    eliminarUsuario(
            @PathVariable Long id) {

        usuarioService
                .eliminarDefinitivamente(
                        id
                );

        return ResponseEntity.ok(
                Map.of(
                        "mensaje",
                        "Usuario eliminado definitivamente"
                )
        );
    }
}