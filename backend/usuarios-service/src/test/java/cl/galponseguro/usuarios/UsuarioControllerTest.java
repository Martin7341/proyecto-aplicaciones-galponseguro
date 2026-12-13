package cl.galponseguro.usuarios;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:testusuarios")
@AutoConfigureMockMvc
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private String login(String correo, String password) throws Exception {
        String cuerpo = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"" + correo + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(cuerpo, "$.token");
    }

    @Test
    void loginCorrectoDevuelveTokenYRol() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"admin@galponseguro.cl\",\"password\":\"Admin1234\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.usuario.rol").value("ADMINISTRADOR"));
    }

    @Test
    void loginConClaveIncorrectaDevuelve401() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"admin@galponseguro.cl\",\"password\":\"mala\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registroCreaOperarioYRechazaCorreoDuplicado() throws Exception {
        String cuerpo = "{\"nombre\":\"Nuevo Usuario\",\"correo\":\"nuevo@correo.cl\",\"password\":\"Clave1234\"}";

        mockMvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("OPERARIO"));

        mockMvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isConflict());
    }

    @Test
    void registroRechazaDatosInvalidos() throws Exception {
        mockMvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"\",\"correo\":\"malo\",\"password\":\"123\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registroPublicoNoPuedeAsignarRolAdministrador() throws Exception {
        mockMvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Intruso Admin\",\"correo\":\"intruso@correo.cl\","
                                + "\"password\":\"Clave1234\",\"rol\":\"ADMINISTRADOR\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void soloElAdministradorListaUsuarios() throws Exception {
        String tokenAdmin = login("admin@galponseguro.cl", "Admin1234");
        String tokenOperario = login("operario@galponseguro.cl", "Opera1234");

        mockMvc.perform(get("/api/usuarios").header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/usuarios").header("Authorization", "Bearer " + tokenOperario))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/usuarios")).andExpect(status().isUnauthorized());
    }

    @Test
    void administradorCambiaRolYEliminaUsuario() throws Exception {
        String tokenAdmin = login("admin@galponseguro.cl", "Admin1234");
        String respuesta = mockMvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Para Borrar\",\"correo\":\"borrar@correo.cl\",\"password\":\"Clave1234\"}"))
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(respuesta, "$.id");

        mockMvc.perform(put("/api/usuarios/" + id + "/rol")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rol\":\"VETERINARIO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("VETERINARIO"));

        mockMvc.perform(delete("/api/usuarios/" + id).header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isNoContent());
    }

    @Test
    void actualizaElPerfilDelUsuarioAutenticado() throws Exception {
        String token = login("vet@galponseguro.cl", "Vet12345");

        mockMvc.perform(put("/api/usuarios/me")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Valeria Editada\",\"correo\":\"vet@galponseguro.cl\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Valeria Editada"));
    }

    @Test
    void recuperaLaContrasenaConElCodigo() throws Exception {
        String solicitud = mockMvc.perform(post("/api/auth/recuperar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"supervisor@galponseguro.cl\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String codigo = JsonPath.read(solicitud, "$.codigoSimulado");

        mockMvc.perform(post("/api/auth/restablecer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"supervisor@galponseguro.cl\",\"codigo\":\"" + codigo
                                + "\",\"nuevaPassword\":\"NuevaClave123\"}"))
                .andExpect(status().isOk());

        login("supervisor@galponseguro.cl", "NuevaClave123");
    }

    @Test
    void codigoDeRecuperacionIncorrectoDevuelve400() throws Exception {
        mockMvc.perform(post("/api/auth/restablecer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"admin@galponseguro.cl\",\"codigo\":\"000000\","
                                + "\"nuevaPassword\":\"Otra12345\"}"))
                .andExpect(status().isBadRequest());
    }
}
