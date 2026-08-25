package com.citasmedicas.backend.repository;

import com.citasmedicas.backend.entity.Clinica;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClinicaRepository
        extends JpaRepository<Clinica, Long> {

    List<Clinica> findByActivoTrue();
}