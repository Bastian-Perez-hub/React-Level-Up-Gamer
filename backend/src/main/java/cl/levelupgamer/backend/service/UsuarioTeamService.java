package cl.levelupgamer.backend.service;

import cl.levelupgamer.backend.dto.UsuarioRequest;
import cl.levelupgamer.backend.dto.UsuarioResponse;
import cl.levelupgamer.backend.exception.ConflictoException;
import cl.levelupgamer.backend.model.UsuarioTeam;
import cl.levelupgamer.backend.repository.UsuarioTeamRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Alta y listado de usuarios del equipo. Los creados aquí siempre son TEAM.
@Service
public class UsuarioTeamService {

    private final UsuarioTeamRepository repositorio;
    private final PasswordEncoder codificador;

    public UsuarioTeamService(UsuarioTeamRepository repositorio, PasswordEncoder codificador) {
        this.repositorio = repositorio;
        this.codificador = codificador;
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest datos) {
        String usuario = datos.usuario().trim().toLowerCase(Locale.ROOT);

        if (repositorio.existsByUsuario(usuario)) {
            throw new ConflictoException("El usuario ya existe");
        }

        UsuarioTeam nuevo = new UsuarioTeam(
                usuario,
                codificador.encode(datos.contrasena()),
                "TEAM");
        return new UsuarioResponse(repositorio.save(nuevo));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return repositorio.findAll().stream()
                .map(UsuarioResponse::new)
                .toList();
    }
}
