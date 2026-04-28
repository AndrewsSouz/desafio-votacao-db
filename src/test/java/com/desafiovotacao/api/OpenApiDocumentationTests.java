package com.desafiovotacao.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasKey;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class OpenApiDocumentationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void exposesOpenApiJsonWithPublicEndpointsAndSchemas() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists())
                .andExpect(jsonPath("$.info.title").value("Sistema de Votacao para Cooperativas"))
                .andExpect(jsonPath("$.info.version").value("v1"))
                .andExpect(jsonPath("$.paths", hasKey("/api/v1/agendas")))
                .andExpect(jsonPath("$.paths", hasKey("/api/v1/agendas/{agendaId}")))
                .andExpect(jsonPath("$.paths", hasKey("/api/v1/agendas/{agendaId}/sessions")))
                .andExpect(jsonPath("$.paths", hasKey("/api/v1/agendas/{agendaId}/votes")))
                .andExpect(jsonPath("$.paths", hasKey("/api/v1/agendas/{agendaId}/result")))
                .andExpect(jsonPath("$.paths['/api/v1/agendas'].post.summary").value("Criar pauta"))
                .andExpect(jsonPath("$.paths['/api/v1/agendas/{agendaId}'].get.summary").value("Consultar pauta"))
                .andExpect(jsonPath("$.paths['/api/v1/agendas/{agendaId}/sessions'].post.summary").value("Abrir sessao de votacao"))
                .andExpect(jsonPath("$.paths['/api/v1/agendas/{agendaId}/votes'].post.summary").value("Registrar voto"))
                .andExpect(jsonPath("$.paths['/api/v1/agendas/{agendaId}/result'].get.summary").value("Consultar resultado"))
                .andExpect(jsonPath("$.components.schemas", hasKey("CreateAgendaRequest")))
                .andExpect(jsonPath("$.components.schemas", hasKey("OpenSessionRequest")))
                .andExpect(jsonPath("$.components.schemas", hasKey("CreateVoteRequest")))
                .andExpect(jsonPath("$.components.schemas", hasKey("ErrorResponse")))
                .andExpect(jsonPath("$.components.schemas.OpenSessionRequest.properties.durationMinutes.example").value(5))
                .andExpect(jsonPath("$.components.schemas.OpenSessionRequest.properties.durationMinutes.maximum").value(1440))
                .andExpect(jsonPath("$.paths['/api/v1/agendas'].post.requestBody.content['application/json'].schema['$ref']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/agendas/{agendaId}/sessions'].post.requestBody.content['application/json'].schema['$ref']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/agendas/{agendaId}/votes'].post.requestBody.content['application/json'].schema['$ref']").exists());
    }

    @Test
    void exposesSwaggerUiShortcut() throws Exception {
        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", containsString("/swagger-ui/index.html")));
    }
}
