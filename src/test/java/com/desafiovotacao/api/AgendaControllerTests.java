package com.desafiovotacao.api;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.desafiovotacao.repository.AgendaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AgendaControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AgendaRepository agendaRepository;

    @BeforeEach
    void setUp() {
        agendaRepository.deleteAll();
    }

    @Test
    void createsAgenda() throws Exception {
        mockMvc.perform(post("/api/v1/agendas")
                        .contentType("application/json")
                        .content("""
                                {
                                  "title": "Aprovar prestacao de contas",
                                  "description": "Votacao da prestacao de contas anual"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, notNullValue()))
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.title").value("Aprovar prestacao de contas"))
                .andExpect(jsonPath("$.description").value("Votacao da prestacao de contas anual"))
                .andExpect(jsonPath("$.createdAt", notNullValue()));
    }

    @Test
    void getsExistingAgenda() throws Exception {
        String location = mockMvc.perform(post("/api/v1/agendas")
                        .contentType("application/json")
                        .content("""
                                {
                                  "title": "Pauta existente",
                                  "description": "Descricao"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getHeader(HttpHeaders.LOCATION);

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Pauta existente"))
                .andExpect(jsonPath("$.description").value("Descricao"))
                .andExpect(jsonPath("$.createdAt", notNullValue()));
    }

    @Test
    void returnsNotFoundForMissingAgenda() throws Exception {
        mockMvc.perform(get("/api/v1/agendas/999999"))
                .andExpect(status().isNotFound());
    }
}
