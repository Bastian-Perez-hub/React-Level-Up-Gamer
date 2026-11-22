package cl.levelupgamer.backend.service;

import cl.levelupgamer.backend.dto.LoginRequest;
import cl.levelupgamer.backend.dto.LoginResponse;
import cl.levelupgamer.backend.exception.CredencialesInvalidasException;
import cl.levelupgamer.backend.model.UsuarioTeam;
import cl.levelupgamer.backend.repository.UsuarioTeamRepository;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Valida credenciales del equipo y entrega el JWT.
@Service
public class AuthService {

    private final UsuarioTeamRepository repositorio;
    private final PasswordEncoder codificador;
    private final JwtService jwt;

    public AuthService(UsuarioTeamRepository repositorio, PasswordEncoder codificador, JwtService jwt) {
        this.repositorio = repositorio;
        this.codificador = codificador;
        this.jwt = jwt;
    }

    @Transactional(readOnly = true)
    public LoginResponse iniciarSesion(LoginRequest datos) {
        String usuario = datos.usuario() == null ? "" : datos.usuario().trim().toLowerCase(Locale.ROOT);
        String contrasena = datos.contrasena() == null ? "" : datos.contrasena();

        UsuarioTeam encontrado = repositorio.findByUsuario(usuario).orElseThrow(
                () -> new CredencialesInvalidasException("Usuario o contraseña incorrectos"));

        if (!codificador.matches(contrasena, encontrado.getContrasena())) {
            throw new CredencialesInvalidasException("Usuario o contraseña incorrectos");
        }

        return new LoginResponse(
                jwt.generarToken(encontrado.getUsuario(), encontrado.getRol()),
                encontrado.getUsuario(),
                encontrado.getRol(),
                jwt.expiracionEnSegundos());
    }
}
