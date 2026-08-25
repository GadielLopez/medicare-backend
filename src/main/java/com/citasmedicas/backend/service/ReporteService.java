package com.citasmedicas.backend.service;

import com.citasmedicas.backend.dto.ReporteConsultaMedicamentoResponse;
import com.citasmedicas.backend.dto.ReporteConsultaResponse;
import com.citasmedicas.backend.dto.ReporteMedicamentoResponse;

import com.citasmedicas.backend.entity.Cita;
import com.citasmedicas.backend.entity.Clinica;
import com.citasmedicas.backend.entity.Consulta;
import com.citasmedicas.backend.entity.DetalleReceta;
import com.citasmedicas.backend.entity.Medico;
import com.citasmedicas.backend.entity.Paciente;
import com.citasmedicas.backend.entity.Receta;

import com.citasmedicas.backend.repository.ConsultaRepository;
import com.citasmedicas.backend.repository.DetalleRecetaRepository;
import com.citasmedicas.backend.repository.RecetaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class ReporteService {

    private final DetalleRecetaRepository detalleRecetaRepository;
    private final ConsultaRepository consultaRepository;
    private final RecetaRepository recetaRepository;

    public ReporteService(
            DetalleRecetaRepository detalleRecetaRepository,
            ConsultaRepository consultaRepository,
            RecetaRepository recetaRepository) {

        this.detalleRecetaRepository =
                detalleRecetaRepository;

        this.consultaRepository =
                consultaRepository;

        this.recetaRepository =
                recetaRepository;
    }

    /* =========================================
       REPORTE DE MEDICAMENTOS RECETADOS
    ========================================= */

    @Transactional(readOnly = true)
    public List<ReporteMedicamentoResponse>
    obtenerMedicamentosRecetados(
            String medicamento,
            String paciente,
            LocalDate desde,
            LocalDate hasta) {

        if (
                desde != null
                &&
                hasta != null
                &&
                desde.isAfter(hasta)
        ) {

            throw new RuntimeException(
                    "La fecha inicial no puede ser posterior a la fecha final"
            );
        }

        String filtroMedicamento =
                normalizar(
                        medicamento
                );

        String filtroPaciente =
                normalizar(
                        paciente
                );

        return detalleRecetaRepository
                .findAll()
                .stream()

                /* =============================
                   FILTRO MEDICAMENTO
                ============================== */

                .filter(detalle -> {

                    if (
                            filtroMedicamento.isBlank()
                    ) {

                        return true;
                    }

                    String nombre =
                            normalizar(
                                    detalle
                                            .getMedicamento()
                                            .getNombre()
                            );

                    return nombre.contains(
                            filtroMedicamento
                    );
                })

                /* =============================
                   FILTRO PACIENTE
                ============================== */

                .filter(detalle -> {

                    if (
                            filtroPaciente.isBlank()
                    ) {

                        return true;
                    }

                    Paciente pacienteEntidad =
                            detalle
                                    .getReceta()
                                    .getConsulta()
                                    .getCita()
                                    .getPaciente();

                    String nombreCompleto =
                            normalizar(
                                    pacienteEntidad
                                            .getUsuario()
                                            .getNombre()
                                    +
                                    " "
                                    +
                                    pacienteEntidad
                                            .getUsuario()
                                            .getApellido()
                            );

                    return nombreCompleto.contains(
                            filtroPaciente
                    );
                })

                /* =============================
                   FILTRO DESDE
                ============================== */

                .filter(detalle -> {

                    if (desde == null) {

                        return true;
                    }

                    LocalDate fecha =
                            detalle
                                    .getReceta()
                                    .getFechaReceta()
                                    .toLocalDate();

                    return !fecha.isBefore(
                            desde
                    );
                })

                /* =============================
                   FILTRO HASTA
                ============================== */

                .filter(detalle -> {

                    if (hasta == null) {

                        return true;
                    }

                    LocalDate fecha =
                            detalle
                                    .getReceta()
                                    .getFechaReceta()
                                    .toLocalDate();

                    return !fecha.isAfter(
                            hasta
                    );
                })

                .map(
                        this::convertirMedicamento
                )

                .sorted(
                        Comparator
                                .comparing(
                                        ReporteMedicamentoResponse
                                                ::getFechaReceta
                                )
                                .reversed()
                )

                .toList();
    }

    /* =========================================
       REPORTE DE CONSULTAS
    ========================================= */

    @Transactional(readOnly = true)
    public List<ReporteConsultaResponse>
    obtenerConsultas(
            Long idConsulta,
            String paciente) {

        String filtroPaciente =
                normalizar(
                        paciente
                );

        return consultaRepository
                .findAll()
                .stream()

                /* =============================
                   FILTRO ID CONSULTA
                ============================== */

                .filter(consulta -> {

                    if (idConsulta == null) {

                        return true;
                    }

                    return consulta
                            .getIdConsulta()
                            .equals(
                                    idConsulta
                            );
                })

                /* =============================
                   FILTRO PACIENTE
                ============================== */

                .filter(consulta -> {

                    if (
                            filtroPaciente.isBlank()
                    ) {

                        return true;
                    }

                    Paciente pacienteEntidad =
                            consulta
                                    .getCita()
                                    .getPaciente();

                    String nombreCompleto =
                            normalizar(
                                    pacienteEntidad
                                            .getUsuario()
                                            .getNombre()
                                    +
                                    " "
                                    +
                                    pacienteEntidad
                                            .getUsuario()
                                            .getApellido()
                            );

                    return nombreCompleto.contains(
                            filtroPaciente
                    );
                })

                .map(
                        this::convertirConsulta
                )

                .sorted(
                        Comparator
                                .comparing(
                                        ReporteConsultaResponse
                                                ::getFechaConsulta
                                )
                                .reversed()
                )

                .toList();
    }

    /* =========================================
       CONVERTIR MEDICAMENTO
    ========================================= */

    private ReporteMedicamentoResponse
    convertirMedicamento(
            DetalleReceta detalle) {

        Receta receta =
                detalle.getReceta();

        Consulta consulta =
                receta.getConsulta();

        Cita cita =
                consulta.getCita();

        Paciente paciente =
                cita.getPaciente();

        Medico medico =
                cita.getMedico();

        String nombrePaciente =
                paciente
                        .getUsuario()
                        .getNombre()
                +
                " "
                +
                paciente
                        .getUsuario()
                        .getApellido();

        String nombreMedico =
                medico
                        .getUsuario()
                        .getNombre()
                +
                " "
                +
                medico
                        .getUsuario()
                        .getApellido();

        String codigoConsulta =
                String.format(
                        "CON-%06d",
                        consulta.getIdConsulta()
                );

        Integer cantidad =
                detalle.getCantidad();

        if (cantidad == null) {

            cantidad = 1;
        }

        return new ReporteMedicamentoResponse(
                detalle.getIdDetalle(),
                receta.getIdReceta(),
                consulta.getIdConsulta(),
                codigoConsulta,
                detalle
                        .getMedicamento()
                        .getNombre(),
                detalle
                        .getMedicamento()
                        .getUnidadMedida(),
                cantidad,
                detalle.getDosis(),
                detalle.getFrecuencia(),
                detalle.getDuracion(),
                nombrePaciente,
                nombreMedico,
                receta.getFechaReceta()
        );
    }

    /* =========================================
       CONVERTIR CONSULTA
    ========================================= */

    private ReporteConsultaResponse
    convertirConsulta(
            Consulta consulta) {

        Cita cita =
                consulta.getCita();

        Paciente paciente =
                cita.getPaciente();

        Medico medico =
                cita.getMedico();

        Clinica clinica =
                cita.getClinica();

        String nombrePaciente =
                paciente
                        .getUsuario()
                        .getNombre()
                +
                " "
                +
                paciente
                        .getUsuario()
                        .getApellido();

        String nombreMedico =
                medico
                        .getUsuario()
                        .getNombre()
                +
                " "
                +
                medico
                        .getUsuario()
                        .getApellido();

        String codigoConsulta =
                String.format(
                        "CON-%06d",
                        consulta.getIdConsulta()
                );

        String codigoCita =
                String.format(
                        "CIT-%06d",
                        cita.getIdCita()
                );

        String nombreClinica =
                null;

        String direccionClinica =
                null;

        if (clinica != null) {

            nombreClinica =
                    clinica.getNombre();

            direccionClinica =
                    clinica.getDireccion();
        }

        List<ReporteConsultaMedicamentoResponse>
                medicamentos =
                obtenerMedicamentosConsulta(
                        consulta.getIdConsulta()
                );

        return new ReporteConsultaResponse(
                consulta.getIdConsulta(),
                codigoConsulta,
                cita.getIdCita(),
                codigoCita,
                nombrePaciente,
                nombreMedico,
                medico.getEspecialidad(),
                nombreClinica,
                direccionClinica,
                cita.getFecha(),
                cita.getHora(),
                consulta.getDiagnostico(),
                consulta.getObservaciones(),
                consulta.getFechaConsulta(),
                medicamentos
        );
    }

    /* =========================================
       MEDICAMENTOS DE UNA CONSULTA
    ========================================= */

    private List<ReporteConsultaMedicamentoResponse>
    obtenerMedicamentosConsulta(
            Long idConsulta) {

        List<Receta> recetas =
                recetaRepository
                        .findByConsultaIdConsulta(
                                idConsulta
                        );

        return recetas
                .stream()
                .flatMap(
                        receta ->
                                detalleRecetaRepository
                                        .findByRecetaIdReceta(
                                                receta.getIdReceta()
                                        )
                                        .stream()
                )
                .map(
                        detalle -> {

                            Integer cantidad =
                                    detalle.getCantidad();

                            if (cantidad == null) {

                                cantidad = 1;
                            }

                            return new ReporteConsultaMedicamentoResponse(
                                    detalle
                                            .getMedicamento()
                                            .getNombre(),
                                    detalle
                                            .getMedicamento()
                                            .getUnidadMedida(),
                                    detalle.getDosis(),
                                    detalle.getFrecuencia(),
                                    detalle.getDuracion(),
                                    cantidad
                            );
                        }
                )
                .toList();
    }

    /* =========================================
       NORMALIZAR TEXTO
    ========================================= */

    private String normalizar(
            String texto) {

        if (texto == null) {

            return "";
        }

        String limpio =
                Normalizer.normalize(
                        texto,
                        Normalizer.Form.NFD
                );

        return limpio
                .replaceAll(
                        "\\p{M}",
                        ""
                )
                .trim()
                .toLowerCase();
    }
}