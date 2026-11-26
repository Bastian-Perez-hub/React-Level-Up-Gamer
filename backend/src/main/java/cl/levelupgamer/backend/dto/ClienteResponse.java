package cl.levelupgamer.backend.dto;

import cl.levelupgamer.backend.model.Cliente;
import java.time.Instant;
import java.time.LocalDate;

// Datos públicos del cliente. Nunca incluye el hash de la contraseña.
public record ClienteResponse(
        Long id,
        String nombre,
        String apellido,
        String email,
        LocalDate fechaNacimiento,
        String telefono,
        Instant fechaCreacion
) {

    public static ClienteResponse desde(Cliente cliente) {
        return new ClienteResponse(
                cliente.getId(),
                cliente.getNombre(),
                cliente.getApellido(),
                cliente.getEmail(),
                cliente.getFechaNacimiento(),
                cliente.getTelefono(),
                cliente.getFechaCreacion());
    }
}
