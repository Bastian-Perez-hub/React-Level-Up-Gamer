package cl.levelupgamer.backend.dto;

import jakarta.validation.constraints.NotBlank;

// Credenciales enviadas desde la pantalla "Nuestro team".
public record LoginRequest(
        @NotBlank(message = "El usuario es obligatorio") String usuario,
        @NotBlank(message = "La contraseña es obligatoria") String contrasena
) {}
