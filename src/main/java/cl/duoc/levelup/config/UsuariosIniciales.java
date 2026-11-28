package cl.duoc.levelup.config;

import cl.duoc.levelup.model.Usuario;
import cl.duoc.levelup.model.Usuario.Rol;
import cl.duoc.levelup.repository.UsuarioRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

@Configuration
public class UsuariosIniciales {

    @Bean
    CommandLineRunner crearUsuariosDemo(
            UsuarioRepository usuarios,
            PasswordEncoder encoder,
            @Value("${APP_DEMO_PASSWORD:}") String password) {

        return args -> {
            if (password.isBlank()) {
                return;
            }

            crear(usuarios, encoder, password,
                "100000001", "Administrador Demo",
                "admin@levelup.test", Rol.ADMIN);

            crear(usuarios, encoder, password,
                "100000002", "Vendedor Demo",
                "vendedor@levelup.test", Rol.VENDEDOR);

            crear(usuarios, encoder, password,
                "100000003", "Cliente Demo",
                "cliente@levelup.test", Rol.CLIENTE);
        };
    }

    private void crear(UsuarioRepository usuarios,
                       PasswordEncoder encoder,
                       String password, String run,
                       String nombre, String correo, Rol rol) {

        if (!usuarios.existsByCorreoIgnoreCase(correo)) {
            usuarios.save(new Usuario(
                run, nombre, "Demo", correo,
                encoder.encode(password),
                LocalDate.of(2000, 1, 1),
                "RM", "Santiago", rol
            ));
        }
    }
}