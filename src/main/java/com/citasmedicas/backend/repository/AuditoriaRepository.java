package com.citasmedicas.backend.repository;

import com.citasmedicas.backend.entity.Auditoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditoriaRepository
        extends JpaRepository<Auditoria, Long> {

    List<Auditoria> findAllByOrderByFechaDesc();

    List<Auditoria> findByUsuarioIdUsuarioOrderByFechaDesc(
            Long idUsuario
    );
}
