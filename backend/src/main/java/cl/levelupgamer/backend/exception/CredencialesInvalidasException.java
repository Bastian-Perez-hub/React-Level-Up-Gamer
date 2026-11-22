package cl.levelupgamer.backend.exception;

// 401: usuario o contraseña del equipo incorrectos.
public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException(String mensaje) {
        super(mensaje);
    }
}
