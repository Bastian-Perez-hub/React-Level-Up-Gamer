package cl.levelupgamer.backend.dto;

import cl.levelupgamer.backend.model.UsuarioTeam;

// Datos públicos de un usuario del equipo. Nunca expone el hash BCrypt.
public record UsuarioResponse(Long id, String usuario, String rol) {

    public UsuarioResponse(UsuarioTeam usuarioTeam) {
        this(usuarioTeam.getId(), usuarioTeam.getUsuario(), usuarioTeam.getRol());
    }
}
