package com.citasmedicas.backend.repository;

import com.citasmedicas.backend.entity.Medicamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicamentoRepository
        extends JpaRepository<Medicamento, Long> {

    List<Medicamento> findByActivoTrue();

    boolean existsByNombreIgnoreCase(
            String nombre
    );
}