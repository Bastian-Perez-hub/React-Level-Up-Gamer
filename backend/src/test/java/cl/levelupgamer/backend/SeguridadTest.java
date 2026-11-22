package cl.levelupgamer.backend;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

// Pruebas de integración de la autenticación JWT con el contexto real.
@SpringBootTest
@AutoConfigureMockMvc
class SeguridadTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // Nombre distinto por prueba para no chocar con el usuario único.
    private String usuarioNuevo() {
        return "team" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }

    private String login(String usuario, String contrasena) throws Exception {
        String cuerpo = "{\"usuario\":\"" + usuario + "\",\"contrasena\":\"" + contrasena + "\"}";
        String respuesta = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(respuesta).get("token").asText();
    }

    private void crearUsuario(String tokenAdmin, String usuario) throws Exception {
        String cuerpo = "{\"usuario\":\"" + usuario + "\",\"contrasena\":\"clave123\"}";
        mockMvc.perform(post("/api/team/usuarios")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isCreated());
    }

    @Test
    void loginCorrectoDevuelveTokenYrolAdmin() throws Exception {
        String respuesta = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"admin\",\"contrasena\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.usuario").value("admin"))
                .andExpect(jsonPath("$.rol").value("ADMIN"))
                .andExpect(jsonPath("$.expiraEnSegundos").value(7200))
                .andReturn().getResponse().getContentAsString();

        JsonNode datos = objectMapper.readTree(respuesta);
        if (datos.toString().contains("contrasena") || datos.toString().contains("$2a$")) {
            throw new AssertionError("La respuesta de login no debe incluir la contraseña ni su hash");
        }
    }

    @Test
    void loginIncorrectoDevuelve401ConMensaje() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"admin\",\"contrasena\":\"mala123\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Usuario o contraseña incorrectos"));
    }

    @Test
    void rutaProtegidaSinTokenDevuelve401() throws Exception {
        mockMvc.perform(get("/api/compras"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    @Test
    void crearUsuarioConAdminDevuelve201YSiempreEsTeam() throws Exception {
        String tokenAdmin = login("admin", "admin123");
        String usuario = usuarioNuevo();

        String cuerpo = "{\"usuario\":\"" + usuario + "\",\"contrasena\":\"clave123\"}";
        String respuesta = mockMvc.perform(post("/api/team/usuarios")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.usuario").value(usuario))
                .andExpect(jsonPath("$.rol").value("TEAM"))
                .andReturn().getResponse().getContentAsString();

        if (respuesta.contains("contrasena") || respuesta.contains("$2a$")) {
            throw new AssertionError("La respuesta no debe incluir la contraseña ni su hash");
        }
    }

    @Test
    void crearUsuarioConTeamDevuelve403() throws Exception {
        String tokenAdmin = login("admin", "admin123");
        String usuario = usuarioNuevo();
        crearUsuario(tokenAdmin, usuario);
        String tokenTeam = login(usuario, "clave123");

        String cuerpo = "{\"usuario\":\"" + usuarioNuevo() + "\",\"contrasena\":\"clave123\"}";
        mockMvc.perform(post("/api/team/usuarios")
                        .header("Authorization", "Bearer " + tokenTeam)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    @Test
    void usuarioDuplicadoDevuelve409() throws Exception {
        String tokenAdmin = login("admin", "admin123");
        String usuario = usuarioNuevo();
        crearUsuario(tokenAdmin, usuario);

        String cuerpo = "{\"usuario\":\"" + usuario + "\",\"contrasena\":\"clave123\"}";
        mockMvc.perform(post("/api/team/usuarios")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").exists());
    }
}
