package com.citasmedicas.backend.config;

import com.citasmedicas.backend.entity.Rol;
import com.citasmedicas.backend.entity.Usuario;
import com.citasmedicas.backend.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner inicializarAdministrador(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            if (!usuarioRepository.existsByCorreo("admin@medicare.com")) {

                Usuario admin = new Usuario();

                admin.setNombre("Administrador");
                admin.setApellido("Sistema");
                admin.setCorreo("admin@medicare.com");
                admin.setPassword(
                        passwordEncoder.encode("Admin123*")
                );
                admin.setTelefono("00000000");
                admin.setRol(Rol.ADMINISTRADOR);
                admin.setActivo(true);
                admin.setPrimerIngreso(false);

                usuarioRepository.save(admin);

                System.out.println(
                        "======================================"
                );
                System.out.println(
                        "USUARIO ADMINISTRADOR CREADO"
                );
                System.out.println(
                        "Correo: admin@medicare.com"
                );
                System.out.println(
                        "Password: Admin123*"
                );
                System.out.println(
                        "======================================"
                );
            }
        };
    }
}
