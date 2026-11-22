package cl.levelupgamer.backend.config;

import cl.levelupgamer.backend.model.UsuarioTeam;
import cl.levelupgamer.backend.repository.UsuarioTeamRepository;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// Crea el usuario raíz (ADMIN) al arrancar. H2 es en memoria, por lo que en
// cada reinicio vuelve a existir solo este usuario.
@Component
public class InicializadorUsuarios implements ApplicationRunner {

    private final UsuarioTeamRepository repositorio;
    private final PasswordEncoder codificador;

    @Value("${app.admin.usuario}")
    private String usuarioRaiz;

    @Value("${app.admin.contrasena}")
    private String contrasenaRaiz;

    public InicializadorUsuarios(UsuarioTeamRepository repositorio, PasswordEncoder codificador) {
        this.repositorio = repositorio;
        this.codificador = codificador;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        String usuario = usuarioRaiz.trim().toLowerCase(Locale.ROOT);

        if (!repositorio.existsByUsuario(usuario)) {
            repositorio.save(new UsuarioTeam(usuario, codificador.encode(contrasenaRaiz), "ADMIN"));
        }
    }
}
