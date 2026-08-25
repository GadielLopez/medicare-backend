package com.citasmedicas.backend.service;

import com.citasmedicas.backend.entity.Auditoria;
import com.citasmedicas.backend.entity.Usuario;
import com.citasmedicas.backend.repository.AuditoriaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;

    public AuditoriaService(
            AuditoriaRepository auditoriaRepository) {

        this.auditoriaRepository =
                auditoriaRepository;
    }

    public void registrar(
            Usuario usuario,
            String accion,
            String descripcion) {

        Auditoria auditoria =
                new Auditoria();

        auditoria.setUsuario(usuario);
        auditoria.setAccion(accion);
        auditoria.setDescripcion(descripcion);

        auditoriaRepository.save(auditoria);
    }

    public List<Auditoria> listarTodo() {
        return auditoriaRepository
                .findAllByOrderByFechaDesc();
    }

    public List<Auditoria> listarPorUsuario(
            Long idUsuario) {

        return auditoriaRepository
                .findByUsuarioIdUsuarioOrderByFechaDesc(
                        idUsuario
                );
    }
}
