package cl.levelupgamer.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Usuario del equipo (Nuestro team). Nunca se serializa directamente:
// las respuestas usan UsuarioResponse, que no incluye la contraseña.
@Entity
@Table(name = "usuario_team")
public class UsuarioTeam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String usuario;

    @JsonIgnore
    @Column(nullable = false, length = 100)
    private String contrasena;

    // "ADMIN" solo para el usuario raíz; "TEAM" para los creados desde la API.
    @Column(nullable = false, length = 20)
    private String rol;

    public UsuarioTeam() {} // JPA lo exige

    public UsuarioTeam(String usuario, String contrasena, String rol) {
        this.usuario = usuario;
        this.contrasena = contrasena;
        this.rol = rol;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}
