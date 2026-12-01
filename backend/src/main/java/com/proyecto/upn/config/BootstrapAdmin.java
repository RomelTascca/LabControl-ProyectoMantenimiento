package com.proyecto.upn.config;

import com.proyecto.upn.repository.UsuarioRepository;
import com.proyecto.upn.service.UsuarioService;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.beans.factory.annotation.Value;

@Configuration
@Profile("prod")
@ConditionalOnProperty(name = "app.bootstrap.enabled", havingValue = "true")
public class BootstrapAdmin {
    @Bean
    ApplicationRunner crearAdministradorInicial(UsuarioRepository repository, UsuarioService service,
            @Value("${BOOTSTRAP_ADMIN_USERNAME}") String username,
            @Value("${BOOTSTRAP_ADMIN_PASSWORD}") String password,
            @Value("${BOOTSTRAP_ADMIN_EMAIL}") String email) {
        return args -> {
            if (!repository.existsByUsername(username)) {
                service.registrar("Administrador del despliegue", username, email, password, "ADMIN");
            }
        };
    }
}
