package cl.levelupgamer.backend;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;

// Pruebas de integración del registro/login de clientes y sus permisos.
@SpringBootTest
@AutoConfigureMockMvc
class ClienteSeguridadTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtDecoder decoder;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private String emailNuevo() {
        return "cliente" + UUID.randomUUID().toString().replace("-", "").substring(0, 10)
                + "@ejemplo.com";
    }

    private String json(Object... pares) throws Exception {
        Map<String, Object> mapa = new LinkedHashMap<>();
        for (int i = 0; i < pares.length; i += 2) {
            mapa.put((String) pares[i], pares[i + 1]);
        }
        return objectMapper.writeValueAsString(mapa);
    }

    private JsonNode registrarCliente(String email) throws Exception {
        String cuerpo = json(
                "nombre", "Ana",
                "apellido", "Pérez",
                "fechaNacimiento", "2000-05-10",
                "email", email,
                "telefono", "+56912345678",
                "contrasena", "clave123");

        String respuesta = mockMvc.perform(post("/api/clientes/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.nombre").value("Ana"))
                .andReturn().getResponse().getContentAsString();

        if (respuesta.contains("contrasena") || respuesta.contains("$2a$")) {
            throw new AssertionError("La respuesta no debe incluir la contraseña ni su hash");
        }
        return objectMapper.readTree(respuesta);
    }

    private String tokenAdmin() throws Exception {
        String respuesta = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"admin\",\"contrasena\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(respuesta).get("token").asText();
    }

    private String cuerpoCompra(Long clienteId) throws Exception {
        return json("clienteId", clienteId,
                "items", new Object[] { Map.of("codigo", "JM001", "cantidad", 1) });
    }

    @Test
    void registroDevuelveJwtConRolCliente() throws Exception {
        JsonNode cliente = registrarCliente(emailNuevo());

        Jwt jwt = decoder.decode(cliente.get("token").asText());
        if (!"CLIENTE".equals(jwt.getClaimAsString("rol"))) {
            throw new AssertionError("El token del cliente debe tener rol CLIENTE");
        }
        if (cliente.get("clienteId").asLong() != ((Number) jwt.getClaim("clienteId")).longValue()) {
            throw new AssertionError("El token debe incluir el clienteId");
        }
    }

    @Test
    void registroDuplicadoDevuelve409() throws Exception {
        String email = emailNuevo();
        registrarCliente(email);

        String cuerpo = json(
                "nombre", "Ana",
                "apellido", "Pérez",
                "fechaNacimiento", "2000-05-10",
                "email", email,
                "telefono", "+56912345678",
                "contrasena", "clave123");

        mockMvc.perform(post("/api/clientes/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    @Test
    void loginIncorrectoDevuelve401() throws Exception {
        String email = emailNuevo();
        registrarCliente(email);

        mockMvc.perform(post("/api/clientes/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("email", email, "contrasena", "mala123")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Correo o contraseña incorrectos"));
    }

    @Test
    void compraSinTokenDevuelve401() throws Exception {
        mockMvc.perform(post("/api/compras")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoCompra(1L)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    @Test
    void compraConTokenDeEquipoDevuelve403() throws Exception {
        mockMvc.perform(post("/api/compras")
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoCompra(1L)))
                .andExpect(status().isForbidden());
    }

    @Test
    void compraConClienteAjenoDevuelve403() throws Exception {
        JsonNode cliente = registrarCliente(emailNuevo());

        mockMvc.perform(post("/api/compras")
                        .header("Authorization", "Bearer " + cliente.get("token").asText())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoCompra(cliente.get("clienteId").asLong() + 999L)))
                .andExpect(status().isForbidden());
    }

    @Test
    void clienteVeSoloSusCompras() throws Exception {
        JsonNode ana = registrarCliente(emailNuevo());
        JsonNode benjamin = registrarCliente(emailNuevo());
        String tokenAna = ana.get("token").asText();
        String tokenBenjamin = benjamin.get("token").asText();

        mockMvc.perform(post("/api/compras")
                        .header("Authorization", "Bearer " + tokenAna)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoCompra(ana.get("clienteId").asLong())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.clienteId").value(ana.get("clienteId").asLong()));

        mockMvc.perform(post("/api/compras")
                        .header("Authorization", "Bearer " + tokenBenjamin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoCompra(benjamin.get("clienteId").asLong())))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/compras/mias")
                        .header("Authorization", "Bearer " + tokenAna))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].clienteId").value(ana.get("clienteId").asLong()));
    }

    @Test
    void clienteNoPuedeVerVentasGeneralesNiModificarProductos() throws Exception {
        JsonNode cliente = registrarCliente(emailNuevo());
        String token = cliente.get("token").asText();

        mockMvc.perform(get("/api/compras")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/compras/1")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/team/usuarios")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());

        String producto = json(
                "codigo", "JM001",
                "nombre", "Catan",
                "descripcion", "Modificado por un cliente",
                "precio", 1,
                "stock", 1);

        mockMvc.perform(put("/api/productos/JM001")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(producto))
                .andExpect(status().isForbidden());
    }
}
