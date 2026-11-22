package cl.levelupgamer.backend.dto;

// Respuesta del login. No incluye la contraseña ni el hash.
public record LoginResponse(
        String token,
        String usuario,
        String rol,
        long expiraEnSegundos
) {}
