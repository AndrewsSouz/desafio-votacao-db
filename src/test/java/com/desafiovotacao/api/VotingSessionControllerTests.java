package com.desafiovotacao.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class VotingSessionControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void opensSessionWithExplicitDuration() throws Exception {
        Long agendaId = createAgenda();

        String responseBody = mockMvc.perform(post("/api/v1/agendas/{agendaId}/sessions", agendaId)
                        .contentType("application/json")
                        .content("""
                                {
                                  "durationMinutes": 5
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, notNullValue()))
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.agendaId").value(agendaId))
                .andExpect(jsonPath("$.startsAt", notNullValue()))
                .andExpect(jsonPath("$.endsAt", notNullValue()))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode response = objectMapper.readTree(responseBody);
        OffsetDateTime startsAt = OffsetDateTime.parse(response.get("startsAt").asText());
        OffsetDateTime endsAt = OffsetDateTime.parse(response.get("endsAt").asText());
        assertThat(Duration.between(startsAt, endsAt)).isEqualTo(Duration.ofMinutes(5));
    }

    @Test
    void opensSessionWithDefaultDuration() throws Exception {
        Long agendaId = createAgenda();

        String responseBody = mockMvc.perform(post("/api/v1/agendas/{agendaId}/sessions", agendaId)
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode response = objectMapper.readTree(responseBody);
        OffsetDateTime startsAt = OffsetDateTime.parse(response.get("startsAt").asText());
        OffsetDateTime endsAt = OffsetDateTime.parse(response.get("endsAt").asText());
        assertThat(Duration.between(startsAt, endsAt)).isEqualTo(Duration.ofMinutes(1));
    }

    @Test
    void returnsNotFoundWhenAgendaDoesNotExist() throws Exception {
        mockMvc.perform(post("/api/v1/agendas/{agendaId}/sessions", 999999L)
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsDurationAboveOneDay() throws Exception {
        Long agendaId = createAgenda();

        mockMvc.perform(post("/api/v1/agendas/{agendaId}/sessions", agendaId)
                        .contentType("application/json")
                        .content("""
                                {
                                  "durationMinutes": 1441
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsOpeningSessionWhenActiveSessionAlreadyExists() throws Exception {
        Long agendaId = createAgenda();
        mockMvc.perform(post("/api/v1/agendas/{agendaId}/sessions", agendaId)
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/agendas/{agendaId}/sessions", agendaId)
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isConflict());
    }

    private Long createAgenda() throws Exception {
        String responseBody = mockMvc.perform(post("/api/v1/agendas")
                        .contentType("application/json")
                        .content("""
                                {
                                  "title": "Pauta para sessao",
                                  "description": "Descricao"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(responseBody).get("id").asLong();
    }
}
