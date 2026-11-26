package cl.levelupgamer.backend.service;

import cl.levelupgamer.backend.dto.ClienteAuthResponse;
import cl.levelupgamer.backend.dto.ClienteLoginRequest;
import cl.levelupgamer.backend.dto.ClienteRegistroRequest;
import cl.levelupgamer.backend.dto.ClienteResponse;
import cl.levelupgamer.backend.exception.ConflictoException;
import cl.levelupgamer.backend.exception.CredencialesInvalidasException;
import cl.levelupgamer.backend.model.Cliente;
import cl.levelupgamer.backend.repository.ClienteRepository;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Registro y login de clientes de la tienda (rol CLIENTE, JWT de 2 horas).
@Service
public class ClienteService {

    private final ClienteRepository repositorio;
    private final PasswordEncoder codificador;
    private final JwtService jwt;

    public ClienteService(ClienteRepository repositorio, PasswordEncoder codificador, JwtService jwt) {
        this.repositorio = repositorio;
        this.codificador = codificador;
        this.jwt = jwt;
    }

    @Transactional
    public ClienteAuthResponse registrar(ClienteRegistroRequest datos) {
        String email = normalizarEmail(datos.email());

        if (repositorio.existsByEmail(email)) {
            throw new ConflictoException("Ya existe una cuenta con ese correo");
        }

        Cliente cliente = new Cliente(
                datos.nombre().trim(),
                datos.apellido().trim(),
                email,
                datos.fechaNacimiento(),
                datos.telefono().replaceAll("\\s", ""),
                codificador.encode(datos.contrasena()),
                Instant.now());

        return respuestaConToken(repositorio.save(cliente));
    }

    @Transactional(readOnly = true)
    public ClienteAuthResponse login(ClienteLoginRequest datos) {
        Cliente cliente = repositorio.findByEmail(normalizarEmail(datos.email())).orElseThrow(
                () -> new CredencialesInvalidasException("Correo o contraseña incorrectos"));

        if (!codificador.matches(datos.contrasena(), cliente.getContrasena())) {
            throw new CredencialesInvalidasException("Correo o contraseña incorrectos");
        }

        return respuestaConToken(cliente);
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return repositorio.findAll().stream().map(ClienteResponse::desde).toList();
    }

    private ClienteAuthResponse respuestaConToken(Cliente cliente) {
        return new ClienteAuthResponse(
                jwt.generarTokenCliente(cliente.getId(), cliente.getEmail()),
                cliente.getId(),
                cliente.getNombre(),
                cliente.getEmail(),
                jwt.expiracionEnSegundos());
    }

    private String normalizarEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
