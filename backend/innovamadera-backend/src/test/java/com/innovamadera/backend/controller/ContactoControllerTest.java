package com.innovamadera.backend.controller;

import com.innovamadera.backend.entity.ContactoEntity;
import com.innovamadera.backend.repository.ContactoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ContactoController.class)
class ContactoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ContactoRepository repository;

    private static final String JSON_VALIDO =
            "{\"nombre\":\"Ana\",\"email\":\"ana@correo.cl\",\"interes\":\"General\","
                    + "\"mensaje\":\"Quiero saber más del proyecto\"}";

    @Test
    void listarDevuelve200() throws Exception {
        when(repository.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/contactos"))
                .andExpect(status().isOk());
    }

    @Test
    void crearContactoValidoDevuelve201() throws Exception {
        when(repository.save(any(ContactoEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        mockMvc.perform(post("/api/contactos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Ana"));
    }

    @Test
    void crearContactoConCorreoInvalidoDevuelve400() throws Exception {
        String json = "{\"nombre\":\"Ana\",\"email\":\"no-es-correo\","
                + "\"mensaje\":\"Quiero saber más del proyecto\"}";

        mockMvc.perform(post("/api/contactos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.email").exists());
    }

    @Test
    void actualizarContactoInexistenteDevuelve404() throws Exception {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/contactos/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO))
                .andExpect(status().isNotFound());
    }

    @Test
    void eliminarContactoInexistenteDevuelve404() throws Exception {
        when(repository.existsById(99L)).thenReturn(false);

        mockMvc.perform(delete("/api/contactos/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void crearIgnoraElIdEnviado() throws Exception {
        when(repository.save(any(ContactoEntity.class))).thenAnswer(inv -> inv.getArgument(0));
        mockMvc.perform(post("/api/contactos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO.replaceFirst("\\{", "{\"id\":5,")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").doesNotExist());
    }
}
