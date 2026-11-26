package cl.levelupgamer.backend.controller;

import cl.levelupgamer.backend.dto.ClienteAuthResponse;
import cl.levelupgamer.backend.dto.ClienteLoginRequest;
import cl.levelupgamer.backend.dto.ClienteRegistroRequest;
import cl.levelupgamer.backend.dto.ClienteResponse;
import cl.levelupgamer.backend.service.ClienteService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// Rutas públicas: registrar cuenta e iniciar sesión como cliente.
@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService service;

    public ClienteController(ClienteService service) {
        this.service = service;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public ClienteAuthResponse registrar(@Valid @RequestBody ClienteRegistroRequest datos) {
        return service.registrar(datos);
    }

    @PostMapping("/login")
    public ClienteAuthResponse login(@Valid @RequestBody ClienteLoginRequest datos) {
        return service.login(datos);
    }

    // Solo para desarrollo/depuración; aún así queda protegida por SeguridadConfig.
    @GetMapping
    public List<ClienteResponse> listar() {
        return service.listar();
    }
}
