package com.hce.apigateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * El gateway es el unico punto que valida el JWT emitido por Keycloak (perimeter security).
 * Los microservicios de negocio confian en que solo el gateway les llega trafico; en un
 * entorno productivo real conviene ademas validar el JWT en cada microservicio (defensa en
 * profundidad), pero para el alcance de este portafolio se centraliza aqui.
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchanges -> exchanges
                        .pathMatchers(HttpMethod.POST, "/api/expedientes/**").hasAnyAuthority("ROLE_MEDICO", "ROLE_ADMIN")
                        .pathMatchers(HttpMethod.POST, "/api/citas/**").hasAnyAuthority("ROLE_MEDICO", "ROLE_ENFERMERO", "ROLE_ADMIN")
                        .pathMatchers(HttpMethod.PATCH, "/api/citas/**").hasAnyAuthority("ROLE_MEDICO", "ROLE_ENFERMERO", "ROLE_ADMIN")
                        .pathMatchers(HttpMethod.POST, "/api/recetas/**").hasAnyAuthority("ROLE_MEDICO", "ROLE_ADMIN")
                        .pathMatchers(HttpMethod.PATCH, "/api/recetas/**").hasAnyAuthority("ROLE_MEDICO", "ROLE_ADMIN")
                        .pathMatchers("/api/auditoria/**").hasAuthority("ROLE_ADMIN")
                        .anyExchange().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(keycloakAuthenticationConverter())));
        return http.build();
    }

    /**
     * Keycloak coloca los roles de realm en el claim "realm_access.roles", no en "scope"
     * como asume el converter por defecto de Spring Security. Este converter los mapea
     * a authorities con prefijo ROLE_ para poder usar hasAnyAuthority/hasRole.
     */
    private ReactiveJwtAuthenticationConverterAdapter keycloakAuthenticationConverter() {
        org.springframework.core.convert.converter.Converter<Jwt, AbstractAuthenticationToken> delegate =
                jwt -> {
                    Collection<GrantedAuthority> authorities = extractRealmRoles(jwt);
                    return new org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken(jwt, authorities);
                };

        return new ReactiveJwtAuthenticationConverterAdapter(delegate::convert);
    }

    @SuppressWarnings("unchecked")
    private Collection<GrantedAuthority> extractRealmRoles(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        if (realmAccess == null || !realmAccess.containsKey("roles")) {
            return List.of();
        }
        List<String> roles = (List<String>) realmAccess.get("roles");
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(Collectors.toList());
    }
}
