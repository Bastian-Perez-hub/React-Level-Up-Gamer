package cl.levelupgamer.backend.controller;

import cl.levelupgamer.backend.dto.LoginRequest;
import cl.levelupgamer.backend.dto.LoginResponse;
import cl.levelupgamer.backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Login del equipo: ruta pública, devuelve un JWT firmado.
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest datos) {
        return service.iniciarSesion(datos);
    }
}
