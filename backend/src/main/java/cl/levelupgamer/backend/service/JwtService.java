package cl.levelupgamer.backend.service;

import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

// Firma los JWT HS256 con el claim "rol" que luego usa Spring Security.
@Service
public class JwtService {

    private final JwtEncoder codificador;
    private final long minutosExpiracion;

    public JwtService(JwtEncoder codificador,
            @Value("${jwt.expiracion-minutos}") long minutosExpiracion) {
        this.codificador = codificador;
        this.minutosExpiracion = minutosExpiracion;
    }

    public String generarToken(String usuario, String rol) {
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(usuario)
                .claim("rol", rol)
                .issuedAt(ahora)
                .expiresAt(ahora.plusSeconds(minutosExpiracion * 60))
                .build();
        return codificador.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    // Los clientes llevan además su id: el backend lo usa para asociar y filtrar compras.
    public String generarTokenCliente(Long clienteId, String email) {
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(email)
                .claim("rol", "CLIENTE")
                .claim("clienteId", clienteId)
                .issuedAt(ahora)
                .expiresAt(ahora.plusSeconds(minutosExpiracion * 60))
                .build();
        return codificador.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    public long expiracionEnSegundos() {
        return minutosExpiracion * 60;
    }
}
