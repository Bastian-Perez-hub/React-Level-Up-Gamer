package cl.levelupgamer.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Credenciales del formulario "Iniciar sesión".
public record ClienteLoginRequest(
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene el formato correcto")
        @Size(max = 150, message = "El correo es demasiado largo")
        String email,

        @NotBlank(message = "La contraseña es obligatoria")
        String contrasena
) {}
