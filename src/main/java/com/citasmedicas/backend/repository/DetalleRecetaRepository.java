package com.citasmedicas.backend.repository;

import com.citasmedicas.backend.entity.DetalleReceta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DetalleRecetaRepository
        extends JpaRepository<DetalleReceta, Long> {

    List<DetalleReceta> findByRecetaIdReceta(
            Long idReceta
    );

    List<DetalleReceta> findByMedicamentoIdMedicamento(
            Long idMedicamento
    );
}