package cl.galponseguro.galpones;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:testgalpones")
@AutoConfigureMockMvc
class GalponControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listaLosGalponesIniciales() throws Exception {
        mockMvc.perform(get("/api/galpones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(3)));
    }

    @Test
    void creaActualizaYEliminaUnGalpon() throws Exception {
        String cuerpo = "{\"nombre\":\"Galpón Test\",\"temperatura\":25.5,\"humedad\":60}";

        String respuesta = mockMvc.perform(post("/api/galpones")
                        .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Galpón Test"))
                .andReturn().getResponse().getContentAsString();

        String id = respuesta.replaceAll(".*\"id\":(\\d+).*", "$1");

        mockMvc.perform(put("/api/galpones/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Galpón Editado\",\"temperatura\":30.0,\"humedad\":70}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Galpón Editado"));

        mockMvc.perform(delete("/api/galpones/" + id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/galpones/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void rechazaDatosInvalidos() throws Exception {
        mockMvc.perform(post("/api/galpones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"\",\"temperatura\":99,\"humedad\":150}"))
                .andExpect(status().isBadRequest());
    }
}
