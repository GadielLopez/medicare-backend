package com.citasmedicas.backend.service;

import com.citasmedicas.backend.dto.MedicamentoRequest;
import com.citasmedicas.backend.dto.MedicamentoResponse;

import com.citasmedicas.backend.entity.DetalleReceta;
import com.citasmedicas.backend.entity.Medicamento;
import com.citasmedicas.backend.entity.Rol;
import com.citasmedicas.backend.entity.Usuario;

import com.citasmedicas.backend.repository.DetalleRecetaRepository;
import com.citasmedicas.backend.repository.MedicamentoRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MedicamentoService {

    private final MedicamentoRepository medicamentoRepository;
    private final DetalleRecetaRepository detalleRecetaRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public MedicamentoService(
            MedicamentoRepository medicamentoRepository,
            DetalleRecetaRepository detalleRecetaRepository,
            UsuarioAutenticadoService usuarioAutenticadoService) {

        this.medicamentoRepository =
                medicamentoRepository;

        this.detalleRecetaRepository =
                detalleRecetaRepository;

        this.usuarioAutenticadoService =
                usuarioAutenticadoService;
    }

    /* =========================================
       REGISTRAR
       SOLO ADMIN
    ========================================= */

    @Transactional
    public MedicamentoResponse registrarMedicamento(
            MedicamentoRequest request) {

        validarAdministrador();

        String nombre =
                request
                        .getNombre()
                        .trim();

        if (
                medicamentoRepository
                        .existsByNombreIgnoreCase(
                                nombre
                        )
        ) {

            throw new RuntimeException(
                    "Ya existe un medicamento con ese nombre"
            );
        }

        Medicamento medicamento =
                new Medicamento();

        medicamento.setNombre(
                nombre
        );

        if (
                request.getDescripcion() !=
                        null
        ) {

            medicamento.setDescripcion(
                    request
                            .getDescripcion()
                            .trim()
            );

        } else {

            medicamento.setDescripcion(
                    null
            );
        }

        medicamento.setUnidadMedida(
                request
                        .getUnidadMedida()
                        .trim()
        );

        medicamento.setExistencia(
                request.getExistencia()
        );

        medicamento.setActivo(
                true
        );

        return convertirResponse(
                medicamentoRepository.save(
                        medicamento
                )
        );
    }

    /* =========================================
       LISTAR
       ADMIN + MÉDICO
    ========================================= */

    @Transactional(readOnly = true)
    public List<MedicamentoResponse>
    listarMedicamentos() {

        validarLectura();

        return medicamentoRepository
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
    public List<MedicamentoResponse>
    listarActivos() {

        validarLectura();

        return medicamentoRepository
                .findByActivoTrue()
                .stream()
                .map(
                        this::convertirResponse
                )
                .toList();
    }

    /* =========================================
       BUSCAR
    ========================================= */

    @Transactional(readOnly = true)
    public MedicamentoResponse buscarPorId(
            Long id) {

        validarLectura();

        return convertirResponse(
                buscarMedicamento(
                        id
                )
        );
    }

    /* =========================================
       CAMBIAR ESTADO
       SOLO ADMIN
    ========================================= */

    @Transactional
    public MedicamentoResponse cambiarEstado(
            Long id,
            boolean activo) {

        validarAdministrador();

        Medicamento medicamento =
                buscarMedicamento(
                        id
                );

        medicamento.setActivo(
                activo
        );

        return convertirResponse(
                medicamentoRepository.save(
                        medicamento
                )
        );
    }

    /* =========================================
       ELIMINAR
       SOLO ADMIN
    ========================================= */

    @Transactional
    public void eliminarDefinitivamente(
            Long id) {

        validarAdministrador();

        Medicamento medicamento =
                buscarMedicamento(
                        id
                );

        List<DetalleReceta> detalles =
                detalleRecetaRepository
                        .findByMedicamentoIdMedicamento(
                                id
                        );

        if (!detalles.isEmpty()) {

            detalleRecetaRepository
                    .deleteAllInBatch(
                            detalles
                    );
        }

        medicamentoRepository.delete(
                medicamento
        );

        medicamentoRepository.flush();
    }

    /* =========================================
       SEGURIDAD
    ========================================= */

    private void validarLectura() {

        Usuario usuario =
                usuarioAutenticadoService
                        .obtenerUsuarioActual();

        if (
                usuario.getRol() !=
                        Rol.ADMINISTRADOR
                &&
                usuario.getRol() !=
                        Rol.MEDICO
        ) {

            throw new AccessDeniedException(
                    "No tienes permisos para consultar medicamentos"
            );
        }
    }

    private void validarAdministrador() {

        Usuario usuario =
                usuarioAutenticadoService
                        .obtenerUsuarioActual();

        if (
                usuario.getRol() !=
                        Rol.ADMINISTRADOR
        ) {

            throw new AccessDeniedException(
                    "Solo un administrador puede modificar el inventario"
            );
        }
    }

    /* =========================================
       BUSCAR
    ========================================= */

    private Medicamento buscarMedicamento(
            Long id) {

        return medicamentoRepository
                .findById(
                        id
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Medicamento no encontrado"
                        )
                );
    }

    /* =========================================
       RESPONSE
    ========================================= */

    private MedicamentoResponse convertirResponse(
            Medicamento medicamento) {

        return new MedicamentoResponse(
                medicamento.getIdMedicamento(),
                medicamento.getNombre(),
                medicamento.getDescripcion(),
                medicamento.getUnidadMedida(),
                medicamento.getExistencia(),
                medicamento.getActivo()
        );
    }
}