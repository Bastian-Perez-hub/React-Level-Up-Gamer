package cl.levelupgamer.backend.dto;

// Respuesta de registro/login del cliente: token JWT + datos mínimos para la UI.
public record ClienteAuthResponse(
        String token,
        Long clienteId,
        String nombre,
        String email,
        long expiraEnSegundos
) {}
