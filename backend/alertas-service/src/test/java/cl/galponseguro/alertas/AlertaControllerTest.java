package cl.galponseguro.alertas;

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

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:testalertas")
@AutoConfigureMockMvc
class AlertaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String ALERTA = "{\"galponNombre\":\"Galpón 3\",\"temperatura\":32.0,"
            + "\"humedad\":65,\"nivel\":\"Crítico\",\"fecha\":\"01/01/2026 10:00\","
            + "\"atendida\":false,\"responsable\":\"\",\"accion\":\"\"}";

    @Test
    void creaAtiendeYEliminaUnaAlerta() throws Exception {
        String respuesta = mockMvc.perform(post("/api/alertas")
                        .contentType(MediaType.APPLICATION_JSON).content(ALERTA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.atendida").value(false))
                .andReturn().getResponse().getContentAsString();

        String id = respuesta.replaceAll(".*\"id\":(\\d+).*", "$1");

        mockMvc.perform(put("/api/alertas/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"galponNombre\":\"Galpón 3\",\"temperatura\":32.0,\"humedad\":65,"
                                + "\"nivel\":\"Crítico\",\"fecha\":\"01/01/2026 10:00\",\"atendida\":true,"
                                + "\"responsable\":\"Ana Pérez\",\"accion\":\"Se activó la ventilación\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.atendida").value(true))
                .andExpect(jsonPath("$.responsable").value("Ana Pérez"));

        mockMvc.perform(get("/api/alertas")).andExpect(status().isOk());
        mockMvc.perform(delete("/api/alertas/" + id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/alertas/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void rechazaAlertaSinNombreDeGalpon() throws Exception {
        mockMvc.perform(post("/api/alertas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"galponNombre\":\"\",\"temperatura\":30,\"humedad\":50,"
                                + "\"nivel\":\"Crítico\",\"fecha\":\"x\"}"))
                .andExpect(status().isBadRequest());
    }
}
