package cl.levelupgamer.backend.controller;

import cl.levelupgamer.backend.dto.UsuarioRequest;
import cl.levelupgamer.backend.dto.UsuarioResponse;
import cl.levelupgamer.backend.service.UsuarioTeamService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// Solo ADMIN (regla definida en SeguridadConfig).
@RestController
@RequestMapping("/api/team/usuarios")
public class UsuarioTeamController {

    private final UsuarioTeamService service;

    public UsuarioTeamController(UsuarioTeamService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse crear(@Valid @RequestBody UsuarioRequest datos) {
        return service.crear(datos);
    }

    @GetMapping
    public List<UsuarioResponse> listar() {
        return service.listar();
    }
}
