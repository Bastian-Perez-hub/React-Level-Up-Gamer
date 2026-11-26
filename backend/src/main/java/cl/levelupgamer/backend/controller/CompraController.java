package cl.levelupgamer.backend.controller;

import cl.levelupgamer.backend.dto.CompraRequest;
import cl.levelupgamer.backend.dto.CompraResponse;
import cl.levelupgamer.backend.service.CompraService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/compras")
public class CompraController {

    private final CompraService service;

    public CompraController(CompraService service) {
        this.service = service;
    }

    // Solo clientes registrados. El id del cliente se toma del JWT y se valida en el servicio.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompraResponse crear(@Valid @RequestBody CompraRequest request, Authentication autenticacion) {
        return service.crear(request, clienteIdToken(autenticacion));
    }

    // Historial del cliente en sesión (sin parámetros: no se puede pedir el de otro).
    @GetMapping("/mias")
    public List<CompraResponse> listarMias(Authentication autenticacion) {
        return service.listarPorCliente(clienteIdToken(autenticacion));
    }

    @GetMapping
    public List<CompraResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public CompraResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    private Long clienteIdToken(Authentication autenticacion) {
        if (autenticacion == null || !(autenticacion.getPrincipal() instanceof Jwt jwt)) {
            throw new AccessDeniedException("Se requiere un token de cliente");
        }

        Object clienteId = jwt.getClaim("clienteId");
        if (!(clienteId instanceof Number numero)) {
            throw new AccessDeniedException("El token no corresponde a un cliente");
        }

        return numero.longValue();
    }
}
