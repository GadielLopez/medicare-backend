package com.citasmedicas.backend.service;

import com.citasmedicas.backend.dto.RecepcionistaRequest;
import com.citasmedicas.backend.dto.RecepcionistaResponse;
import com.citasmedicas.backend.entity.Recepcionista;
import com.citasmedicas.backend.entity.Rol;
import com.citasmedicas.backend.entity.Usuario;
import com.citasmedicas.backend.repository.RecepcionistaRepository;
import com.citasmedicas.backend.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RecepcionistaService {

    private final RecepcionistaRepository recepcionistaRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public RecepcionistaService(
            RecepcionistaRepository recepcionistaRepository,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.recepcionistaRepository = recepcionistaRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public RecepcionistaResponse registrarRecepcionista(
            RecepcionistaRequest request) {

        if (usuarioRepository.existsByCorreo(request.getCorreo())) {
            throw new RuntimeException(
                    "Ya existe un usuario con ese correo"
            );
        }

        Usuario usuario = new Usuario();

        usuario.setNombre(request.getNombre());
        usuario.setApellido(request.getApellido());
        usuario.setCorreo(request.getCorreo());
        usuario.setTelefono(request.getTelefono());

        usuario.setPassword(
                passwordEncoder.encode(request.getCorreo())
        );

        usuario.setRol(Rol.RECEPCIONISTA);
        usuario.setActivo(true);
        usuario.setPrimerIngreso(true);

        Usuario usuarioGuardado =
                usuarioRepository.save(usuario);

        Recepcionista recepcionista =
                new Recepcionista();

        recepcionista.setUsuario(usuarioGuardado);

        Recepcionista recepcionistaGuardado =
                recepcionistaRepository.save(recepcionista);

        return convertirResponse(recepcionistaGuardado);
    }

    public List<RecepcionistaResponse> listarRecepcionistas() {

        return recepcionistaRepository.findAll()
                .stream()
                .map(this::convertirResponse)
                .toList();
    }

    public RecepcionistaResponse buscarPorId(Long id) {

        Recepcionista recepcionista =
                recepcionistaRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Recepcionista no encontrada"
                                )
                        );

        return convertirResponse(recepcionista);
    }

    private RecepcionistaResponse convertirResponse(
            Recepcionista recepcionista) {

        Usuario usuario = recepcionista.getUsuario();

        return new RecepcionistaResponse(
                recepcionista.getIdRecepcionista(),
                usuario.getIdUsuario(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getCorreo(),
                usuario.getTelefono()
        );
    }
}
