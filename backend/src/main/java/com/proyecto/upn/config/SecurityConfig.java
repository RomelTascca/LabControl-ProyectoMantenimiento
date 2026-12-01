package com.proyecto.upn.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {

        return configuration.getAuthenticationManager();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("roles");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);

        return converter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter jwtAuthenticationConverter,
            RespuestasSeguridadJson respuestasSeguridad)
            throws Exception {

        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/actuator/health").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/login",
                                "/api/usuarios/registro")
                        .permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/laboratorios",
                                "/api/laboratorios/**",
                                "/api/equipos",
                                "/api/equipos/**")
                        .hasAnyRole("ADMIN", "RESPONSABLE", "TECNICO")

                        .requestMatchers(
                                "/api/laboratorios",
                                "/api/laboratorios/**",
                                "/api/equipos",
                                "/api/equipos/**")
                        .hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/solicitudes",
                                "/api/solicitudes/*")
                        .hasAnyRole("ADMIN", "RESPONSABLE", "TECNICO")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/solicitudes")
                        .hasAnyRole("ADMIN", "RESPONSABLE")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/solicitudes/*")
                        .hasAnyRole("ADMIN", "RESPONSABLE")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/solicitudes/*")
                        .hasAnyRole("ADMIN", "RESPONSABLE")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/solicitudes/*/tecnico")
                        .hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/solicitudes/*/estado")
                        .hasAnyRole("ADMIN", "TECNICO")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/usuarios/tecnicos")
                        .hasRole("ADMIN")

                        .anyRequest().denyAll())

                // Corrección Entrega 5: 401 y 403 con cuerpo JSON.
                .exceptionHandling(errores -> errores
                        .authenticationEntryPoint(respuestasSeguridad)
                        .accessDeniedHandler(respuestasSeguridad))

                .oauth2ResourceServer(oauth2 -> oauth2
                        .authenticationEntryPoint(respuestasSeguridad)
                        .accessDeniedHandler(respuestasSeguridad)
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(
                                        jwtAuthenticationConverter)))

                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable);

        return http.build();
    }
}