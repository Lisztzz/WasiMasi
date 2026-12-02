package com.wasimasi.api.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * Seguridad de la API (Spring Security + JWT).
 *
 * Autenticacion: el usuario hace login (US02) y recibe un JWT firmado con
 * HS256. En cada request protegido lo envia en el header
 * "Authorization: Bearer <token>".
 *
 * Autorizacion por rol (claim "roles" del token -> ROLE_BUSCADOR / ROLE_ANFITRION):
 *  - Publico: registro y login.
 *  - Solo ANFITRION: publicar una habitacion (US06).
 *  - Cualquier usuario autenticado: buscar (US08), ver detalle (US11),
 *    ver usuarios y su estado de verificacion (US05).
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String CLAIM_ROLES = "roles";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JsonAuthenticationEntryPoint authenticationEntryPoint,
                                                   JsonAccessDeniedHandler accessDeniedHandler) throws Exception {
        http
                // CORS: usa el bean CorsConfigurationSource definido en CorsConfig
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Las rutas no incluyen el context-path /api
                        .requestMatchers(HttpMethod.POST, "/auth/registro", "/auth/login").permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/publicaciones").hasRole("ANFITRION")
                        .requestMatchers(HttpMethod.GET, "/publicaciones/mias").hasRole("ANFITRION")
                        .requestMatchers(HttpMethod.PUT, "/publicaciones/{id}", "/publicaciones/{id}/vivienda").hasRole("ANFITRION")
                        .requestMatchers(HttpMethod.PATCH, "/publicaciones/{id}/estado").hasRole("ANFITRION")
                        .requestMatchers(HttpMethod.POST, "/visitas").hasRole("BUSCADOR")
                        .requestMatchers(HttpMethod.GET, "/visitas/mis-visitas").hasRole("ANFITRION")
                        .requestMatchers(HttpMethod.GET, "/visitas/mis-solicitudes").hasRole("BUSCADOR")
                        .requestMatchers("/usuarios/me/perfil-anfitrion").hasRole("ANFITRION")
                        .requestMatchers(HttpMethod.PATCH, "/visitas/*/respuesta").hasRole("ANFITRION")
                        .requestMatchers(HttpMethod.GET, "/visitas/publicacion/*/interesados").hasRole("ANFITRION")
                        .requestMatchers(HttpMethod.GET, "/reportes/**").hasRole("ANFITRION")
                        .requestMatchers("/viviendas").hasRole("ANFITRION")
                        .requestMatchers(HttpMethod.GET, "/publicaciones/{publicacionId}/contacto").hasRole("BUSCADOR")
                        .requestMatchers(HttpMethod.POST, "/publicaciones/{publicacionId}/contacto").hasRole("BUSCADOR")
                        .requestMatchers(HttpMethod.POST, "/agente/acciones/**").hasRole("BUSCADOR")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler));
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecretKey jwtSecretKey(@Value("${wasimasi.jwt.secret}") String secret) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException(
                    "wasimasi.jwt.secret debe tener al menos 32 caracteres para firmar con HS256");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtSecretKey));
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey jwtSecretKey) {
        return NimbusJwtDecoder.withSecretKey(jwtSecretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    /** Convierte el claim "roles" del token en authorities ROLE_xxx. */
    private JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName(CLAIM_ROLES);
        authorities.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);
        return converter;
    }
}
