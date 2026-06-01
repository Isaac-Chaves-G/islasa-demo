package com.icesi.fitnessapp.api.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class RestSecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    @Order(1)
    public SecurityFilterChain restSecurityFilterChain(HttpSecurity http) throws Exception {
        http
            .securityMatcher("/api/**")
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session ->
                    session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers("/api/auth/**").permitAll()
                    .requestMatchers("/api/roles/**", "/api/permisos/**").hasAuthority("MANAGE_ROLES")
                    .requestMatchers("/api/usuarios/**").hasAnyAuthority(
                            "READ_USERS", "WRITE_USERS", "DELETE_USERS", "MANAGE_ROLES")
                    .requestMatchers(HttpMethod.GET, "/api/fitness/ejercicios", "/api/fitness/ejercicios/**").hasAuthority("READ_EJERCICIOS")
                    .requestMatchers(HttpMethod.POST, "/api/fitness/ejercicios", "/api/fitness/ejercicios/**").hasAnyAuthority("WRITE_EJERCICIOS", "WRITE_RUTINAS")
                    .requestMatchers(HttpMethod.PUT, "/api/fitness/ejercicios/**").hasAnyAuthority("WRITE_EJERCICIOS", "WRITE_RUTINAS")
                    .requestMatchers(HttpMethod.DELETE, "/api/fitness/ejercicios/**").hasAnyAuthority("WRITE_EJERCICIOS", "WRITE_RUTINAS")
                    .requestMatchers("/api/fitness/rutinas", "/api/fitness/rutinas/**").hasAnyAuthority("READ_RUTINAS", "WRITE_RUTINAS")
                    .requestMatchers("/api/fitness/progreso", "/api/fitness/progreso/**").hasAnyAuthority("READ_PROGRESO", "WRITE_PROGRESO")
                    .requestMatchers(HttpMethod.GET, "/api/fitness/eventos", "/api/fitness/eventos/**").hasAuthority("READ_EVENTOS")
                    .requestMatchers("/api/fitness/eventos", "/api/fitness/eventos/**").hasAuthority("WRITE_EVENTOS")
                    .requestMatchers("/api/fitness/entrenador/**").hasAnyAuthority("READ_USERS", "WRITE_RECOMENDACIONES")
                    .requestMatchers("/api/fitness/admin/**").hasAuthority("MANAGE_ROLES")
                    .requestMatchers("/api/fitness/recomendaciones/**").hasAnyAuthority("READ_PROGRESO", "WRITE_RECOMENDACIONES")
                    .requestMatchers("/api/fitness/reportes/**").hasAuthority("READ_REPORTES")
                    .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                    .anyRequest().authenticated())
            .exceptionHandling(ex -> ex                           // 👈 esto es lo que falta
                .accessDeniedHandler((request, response, e) -> {
                    response.setStatus(403);
                    response.setContentType("application/json");
                    response.getWriter().write(
                        "{\"status\":403,\"error\":\"Forbidden\",\"message\":\"Acceso denegado\"}");
                })
                .authenticationEntryPoint((request, response, e) -> {
                    response.setStatus(401);
                    response.setContentType("application/json");
                    response.getWriter().write(
                        "{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"Token requerido o inválido\"}");
                })
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
