package cl.levelupgamer.backend.repository;

import cl.levelupgamer.backend.model.UsuarioTeam;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioTeamRepository extends JpaRepository<UsuarioTeam, Long> {

    Optional<UsuarioTeam> findByUsuario(String usuario);

    boolean existsByUsuario(String usuario);
}
