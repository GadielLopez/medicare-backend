package com.citasmedicas.backend.service;

import com.citasmedicas.backend.dto.ClinicaRequest;
import com.citasmedicas.backend.dto.ClinicaResponse;
import com.citasmedicas.backend.entity.Clinica;
import com.citasmedicas.backend.repository.ClinicaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClinicaService {

    private final ClinicaRepository clinicaRepository;
    private final EliminacionDatosService eliminacionDatosService;

    public ClinicaService(
            ClinicaRepository clinicaRepository,
            EliminacionDatosService eliminacionDatosService) {

        this.clinicaRepository =
                clinicaRepository;

        this.eliminacionDatosService =
                eliminacionDatosService;
    }

    public ClinicaResponse registrarClinica(
            ClinicaRequest request) {

        Clinica clinica =
                new Clinica();

        clinica.setNombre(
                request.getNombre()
        );

        clinica.setDireccion(
                request.getDireccion()
        );

        clinica.setTelefono(
                request.getTelefono()
        );

        clinica.setActivo(
                true
        );

        Clinica guardada =
                clinicaRepository.save(
                        clinica
                );

        return convertirResponse(
                guardada
        );
    }

    public List<ClinicaResponse> listarClinicas() {

        return clinicaRepository
                .findAll()
                .stream()
                .map(this::convertirResponse)
                .toList();
    }

    public List<ClinicaResponse> listarClinicasActivas() {

        return clinicaRepository
                .findByActivoTrue()
                .stream()
                .map(this::convertirResponse)
                .toList();
    }

    public ClinicaResponse buscarPorId(
            Long id) {

        return convertirResponse(
                buscarClinica(id)
        );
    }

    @Transactional
    public void cambiarEstado(
            Long id,
            boolean activo) {

        Clinica clinica =
                buscarClinica(id);

        clinica.setActivo(
                activo
        );

        clinicaRepository.save(
                clinica
        );
    }

    /* =========================================
       ELIMINAR DEFINITIVAMENTE
    ========================================= */

    @Transactional
    public void eliminarDefinitivamente(
            Long id) {

        Clinica clinica =
                buscarClinica(id);

        eliminacionDatosService
                .eliminarDatosClinica(
                        clinica
                );

        clinicaRepository.delete(
                clinica
        );

        clinicaRepository.flush();
    }

    private Clinica buscarClinica(
            Long id) {

        return clinicaRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Clínica no encontrada"
                        )
                );
    }

    private ClinicaResponse convertirResponse(
            Clinica clinica) {

        return new ClinicaResponse(
                clinica.getIdClinica(),
                clinica.getNombre(),
                clinica.getDireccion(),
                clinica.getTelefono(),
                clinica.getActivo()
        );
    }
}