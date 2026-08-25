package com.citasmedicas.backend.service;

import com.citasmedicas.backend.dto.DetalleRecetaRequest;
import com.citasmedicas.backend.dto.DetalleRecetaResponse;
import com.citasmedicas.backend.dto.RecetaRequest;
import com.citasmedicas.backend.dto.RecetaResponse;

import com.citasmedicas.backend.entity.Consulta;
import com.citasmedicas.backend.entity.DetalleReceta;
import com.citasmedicas.backend.entity.Medicamento;
import com.citasmedicas.backend.entity.Receta;
import com.citasmedicas.backend.entity.Rol;
import com.citasmedicas.backend.entity.Usuario;

import com.citasmedicas.backend.repository.ConsultaRepository;
import com.citasmedicas.backend.repository.DetalleRecetaRepository;
import com.citasmedicas.backend.repository.MedicamentoRepository;
import com.citasmedicas.backend.repository.RecetaRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RecetaService {

    private final RecetaRepository recetaRepository;
    private final DetalleRecetaRepository detalleRepository;
    private final ConsultaRepository consultaRepository;
    private final MedicamentoRepository medicamentoRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public RecetaService(
            RecetaRepository recetaRepository,
            DetalleRecetaRepository detalleRepository,
            ConsultaRepository consultaRepository,
            MedicamentoRepository medicamentoRepository,
            UsuarioAutenticadoService usuarioAutenticadoService) {

        this.recetaRepository =
                recetaRepository;

        this.detalleRepository =
                detalleRepository;

        this.consultaRepository =
                consultaRepository;

        this.medicamentoRepository =
                medicamentoRepository;

        this.usuarioAutenticadoService =
                usuarioAutenticadoService;
    }

    /* =========================================
       CREAR RECETA
    ========================================= */

    @Transactional
    public RecetaResponse registrarReceta(
            RecetaRequest request) {

        Usuario usuario =
                obtenerUsuarioClinico();

        Consulta consulta =
                consultaRepository
                        .findById(
                                request.getIdConsulta()
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "La consulta no existe"
                                )
                        );

        validarAccesoConsulta(
                consulta,
                usuario
        );

        Receta receta =
                new Receta();

        receta.setConsulta(
                consulta
        );

        if (
                request.getIndicacionesGenerales() !=
                        null
        ) {

            receta.setIndicacionesGenerales(
                    request
                            .getIndicacionesGenerales()
                            .trim()
            );
        }

        Receta recetaGuardada =
                recetaRepository.save(
                        receta
                );

        if (
                request.getMedicamentos() !=
                        null
        ) {

            for (
                    DetalleRecetaRequest item :
                    request.getMedicamentos()
            ) {

                crearDetalle(
                        recetaGuardada,
                        item
                );
            }
        }

        return convertirResponse(
                recetaGuardada
        );
    }

    /* =========================================
       BUSCAR
    ========================================= */

    @Transactional(readOnly = true)
    public RecetaResponse buscarPorId(
            Long id) {

        Usuario usuario =
                obtenerUsuarioClinico();

        Receta receta =
                buscarReceta(
                        id
                );

        validarAccesoReceta(
                receta,
                usuario
        );

        return convertirResponse(
                receta
        );
    }

    /* =========================================
       LISTAR POR CONSULTA
    ========================================= */

    @Transactional(readOnly = true)
    public List<RecetaResponse>
    listarPorConsulta(
            Long idConsulta) {

        Usuario usuario =
                obtenerUsuarioClinico();

        Consulta consulta =
                consultaRepository
                        .findById(
                                idConsulta
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "La consulta no existe"
                                )
                        );

        validarAccesoConsulta(
                consulta,
                usuario
        );

        return recetaRepository
                .findByConsultaIdConsulta(
                        idConsulta
                )
                .stream()
                .map(
                        this::convertirResponse
                )
                .toList();
    }

    /* =========================================
       AGREGAR MEDICAMENTO
    ========================================= */

    @Transactional
    public RecetaResponse agregarMedicamento(
            Long idReceta,
            DetalleRecetaRequest request) {

        Usuario usuario =
                obtenerUsuarioClinico();

        Receta receta =
                buscarReceta(
                        idReceta
                );

        validarAccesoReceta(
                receta,
                usuario
        );

        crearDetalle(
                receta,
                request
        );

        return convertirResponse(
                receta
        );
    }

    /* =========================================
       QUITAR MEDICAMENTO
    ========================================= */

    @Transactional
    public RecetaResponse quitarMedicamento(
            Long idReceta,
            Long idDetalle) {

        Usuario usuario =
                obtenerUsuarioClinico();

        Receta receta =
                buscarReceta(
                        idReceta
                );

        validarAccesoReceta(
                receta,
                usuario
        );

        DetalleReceta detalle =
                detalleRepository
                        .findById(
                                idDetalle
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Detalle de receta no encontrado"
                                )
                        );

        if (
                !detalle
                        .getReceta()
                        .getIdReceta()
                        .equals(
                                idReceta
                        )
        ) {

            throw new RuntimeException(
                    "El medicamento no pertenece a esta receta"
            );
        }

        devolverExistencia(
                detalle
        );

        detalleRepository.delete(
                detalle
        );

        detalleRepository.flush();

        return convertirResponse(
                receta
        );
    }

    /* =========================================
       ELIMINAR RECETA
    ========================================= */

    @Transactional
    public void eliminarReceta(
            Long idReceta) {

        Usuario usuario =
                obtenerUsuarioClinico();

        Receta receta =
                buscarReceta(
                        idReceta
                );

        validarAccesoReceta(
                receta,
                usuario
        );

        List<DetalleReceta> detalles =
                detalleRepository
                        .findByRecetaIdReceta(
                                idReceta
                        );

        for (
                DetalleReceta detalle :
                detalles
        ) {

            devolverExistencia(
                    detalle
            );
        }

        if (!detalles.isEmpty()) {

            detalleRepository
                    .deleteAllInBatch(
                            detalles
                    );
        }

        recetaRepository.delete(
                receta
        );

        recetaRepository.flush();
    }

    /* =========================================
       CREAR DETALLE
       + RESTAR INVENTARIO
    ========================================= */

    private void crearDetalle(
            Receta receta,
            DetalleRecetaRequest request) {

        Medicamento medicamento =
                medicamentoRepository
                        .findById(
                                request.getIdMedicamento()
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Medicamento no encontrado"
                                )
                        );

        if (
                !Boolean.TRUE.equals(
                        medicamento.getActivo()
                )
        ) {

            throw new RuntimeException(
                    "El medicamento seleccionado está inactivo"
            );
        }

        boolean yaExiste =
                detalleRepository
                        .findByRecetaIdReceta(
                                receta.getIdReceta()
                        )
                        .stream()
                        .anyMatch(
                                detalle ->
                                        detalle
                                                .getMedicamento()
                                                .getIdMedicamento()
                                                .equals(
                                                        medicamento
                                                                .getIdMedicamento()
                                                )
                        );

        if (yaExiste) {

            throw new RuntimeException(
                    "Este medicamento ya está incluido en la receta"
            );
        }

        Integer cantidad =
                request.getCantidad();

        if (
                cantidad == null
                ||
                cantidad <= 0
        ) {

            throw new RuntimeException(
                    "La cantidad debe ser mayor a cero"
            );
        }

        Integer existenciaActual =
                medicamento.getExistencia();

        if (
                existenciaActual ==
                        null
        ) {

            existenciaActual =
                    0;
        }

        if (
                cantidad >
                        existenciaActual
        ) {

            throw new RuntimeException(
                    "Existencia insuficiente para "
                    + medicamento.getNombre()
                    + ". Disponible: "
                    + existenciaActual
                    + ", solicitado: "
                    + cantidad
            );
        }

        DetalleReceta detalle =
                new DetalleReceta();

        detalle.setReceta(
                receta
        );

        detalle.setMedicamento(
                medicamento
        );

        detalle.setDosis(
                request
                        .getDosis()
                        .trim()
        );

        detalle.setFrecuencia(
                request
                        .getFrecuencia()
                        .trim()
        );

        if (
                request.getDuracion() !=
                        null
        ) {

            detalle.setDuracion(
                    request
                            .getDuracion()
                            .trim()
            );
        }

        detalle.setCantidad(
                cantidad
        );

        medicamento.setExistencia(
                existenciaActual -
                cantidad
        );

        medicamentoRepository.save(
                medicamento
        );

        detalleRepository.save(
                detalle
        );
    }

    /* =========================================
       DEVOLVER INVENTARIO
    ========================================= */

    private void devolverExistencia(
            DetalleReceta detalle) {

        Medicamento medicamento =
                detalle.getMedicamento();

        Integer existencia =
                medicamento.getExistencia();

        if (
                existencia == null
        ) {

            existencia =
                    0;
        }

        Integer cantidad =
                detalle.getCantidad();

        if (
                cantidad == null
        ) {

            cantidad =
                    0;
        }

        medicamento.setExistencia(
                existencia +
                cantidad
        );

        medicamentoRepository.save(
                medicamento
        );
    }

    /* =========================================
       SEGURIDAD
    ========================================= */

    private Usuario obtenerUsuarioClinico() {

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
                    "No tienes permisos para acceder a recetas"
            );
        }

        return usuario;
    }

    private void validarAccesoConsulta(
            Consulta consulta,
            Usuario usuario) {

        if (
                usuario.getRol() ==
                        Rol.ADMINISTRADOR
        ) {

            return;
        }

        boolean pertenece =
                consulta
                        .getCita()
                        .getMedico()
                        .getUsuario()
                        .getIdUsuario()
                        .equals(
                                usuario.getIdUsuario()
                        );

        if (!pertenece) {

            throw new AccessDeniedException(
                    "No puedes trabajar con una consulta perteneciente a otro médico"
            );
        }
    }

    private void validarAccesoReceta(
            Receta receta,
            Usuario usuario) {

        validarAccesoConsulta(
                receta.getConsulta(),
                usuario
        );
    }

    /* =========================================
       BUSCAR
    ========================================= */

    private Receta buscarReceta(
            Long id) {

        return recetaRepository
                .findById(
                        id
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Receta no encontrada"
                        )
                );
    }

    /* =========================================
       RESPONSE
    ========================================= */

    private RecetaResponse convertirResponse(
            Receta receta) {

        List<DetalleRecetaResponse> detalles =
                detalleRepository
                        .findByRecetaIdReceta(
                                receta.getIdReceta()
                        )
                        .stream()
                        .map(
                                detalle ->
                                        new DetalleRecetaResponse(
                                                detalle.getIdDetalle(),
                                                detalle
                                                        .getMedicamento()
                                                        .getIdMedicamento(),
                                                detalle
                                                        .getMedicamento()
                                                        .getNombre(),
                                                detalle
                                                        .getMedicamento()
                                                        .getUnidadMedida(),
                                                detalle.getDosis(),
                                                detalle.getFrecuencia(),
                                                detalle.getDuracion(),
                                                detalle.getCantidad()
                                        )
                        )
                        .toList();

        String paciente =
                receta
                        .getConsulta()
                        .getCita()
                        .getPaciente()
                        .getUsuario()
                        .getNombre()
                +
                " "
                +
                receta
                        .getConsulta()
                        .getCita()
                        .getPaciente()
                        .getUsuario()
                        .getApellido();

        return new RecetaResponse(
                receta.getIdReceta(),
                receta
                        .getConsulta()
                        .getIdConsulta(),
                paciente,
                receta.getIndicacionesGenerales(),
                receta.getFechaReceta(),
                detalles
        );
    }
}