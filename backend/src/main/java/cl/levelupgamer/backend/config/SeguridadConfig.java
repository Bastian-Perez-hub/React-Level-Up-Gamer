package cl.levelupgamer.backend.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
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

// Seguridad stateless: el cliente envía el JWT en Authorization: Bearer <token>.
@Configuration
@EnableWebSecurity
public class SeguridadConfig {

    @Value("${jwt.secret}")
    private String secretoJwt;

    @Bean
    public PasswordEncoder codificadorContrasenas() {
        return new BCryptPasswordEncoder();
    }

    // HS256 usa la misma clave para firmar y verificar el token.
    private SecretKey claveJwt() {
        if (secretoJwt == null || secretoJwt.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("jwt.secret debe tener al menos 32 caracteres");
        }
        return new SecretKeySpec(secretoJwt.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    @Bean
    public JwtEncoder codificadorJwt() {
        return NimbusJwtEncoder.withSecretKey(claveJwt())
                .algorithm(MacAlgorithm.HS256)
                .build();
    }

    @Bean
    public JwtDecoder decodificadorJwt() {
        return NimbusJwtDecoder.withSecretKey(claveJwt())
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    // El claim "rol" del JWT se convierte en ROLE_ADMIN / ROLE_TEAM / ROLE_CLIENTE.
    @Bean
    public JwtAuthenticationConverter convertidorJwt() {
        JwtGrantedAuthoritiesConverter autoridades = new JwtGrantedAuthoritiesConverter();
        autoridades.setAuthoritiesClaimName("rol");
        autoridades.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter convertidor = new JwtAuthenticationConverter();
        convertidor.setJwtGrantedAuthoritiesConverter(autoridades);
        return convertidor;
    }

    @Bean
    public SecurityFilterChain cadenaSeguridad(HttpSecurity http, JwtDecoder decodificador,
            JwtAuthenticationConverter convertidor) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .headers(cabeceras -> cabeceras.frameOptions(cuadro -> cuadro.disable()))
            .authorizeHttpRequests(reglas -> reglas
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/clientes/registro",
                        "/api/clientes/login").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/productos", "/api/productos/**").permitAll()
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**",
                        "/h2-console/**", "/error").permitAll()
                // La compra y su historial son exclusivos del cliente autenticado.
                .requestMatchers(HttpMethod.POST, "/api/compras").hasRole("CLIENTE")
                .requestMatchers(HttpMethod.GET, "/api/compras/mias").hasRole("CLIENTE")
                .requestMatchers("/api/team/**").hasRole("ADMIN")
                // Un token de cliente NO debe poder modificar el catálogo.
                .requestMatchers(HttpMethod.POST, "/api/productos", "/api/productos/**").hasAnyRole("ADMIN", "TEAM")
                .requestMatchers(HttpMethod.PUT, "/api/productos", "/api/productos/**").hasAnyRole("ADMIN", "TEAM")
                .requestMatchers(HttpMethod.DELETE, "/api/productos", "/api/productos/**").hasAnyRole("ADMIN", "TEAM")
                .requestMatchers(HttpMethod.GET, "/api/compras", "/api/compras/**").hasAnyRole("ADMIN", "TEAM")
                .anyRequest().authenticated()
            )
            .exceptionHandling(errores -> errores
                .authenticationEntryPoint((peticion, respuesta, excepcion) ->
                    escribirError(respuesta, 401, "Se requiere iniciar sesión para acceder"))
                .accessDeniedHandler((peticion, respuesta, excepcion) ->
                    escribirError(respuesta, 403, "No tiene permisos para realizar esta acción"))
            )
            .oauth2ResourceServer(recurso -> recurso.jwt(jwt -> jwt
                .decoder(decodificador)
                .jwtAuthenticationConverter(convertidor)));

        return http.build();
    }

    private static void escribirError(jakarta.servlet.http.HttpServletResponse respuesta,
            int estado, String mensaje) throws IOException {
        respuesta.setStatus(estado);
        respuesta.setContentType(MediaType.APPLICATION_JSON_VALUE);
        respuesta.setCharacterEncoding(StandardCharsets.UTF_8.name());
        respuesta.getWriter().write("{\"mensaje\":\"" + mensaje + "\"}");
    }
}
