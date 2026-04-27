package com.desafiovotacao.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ResultControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void returnsApprovedResultWhenYesVotesAreGreaterThanNoVotes() throws Exception {
        Long agendaId = createAgenda();
        openSession(agendaId);
        vote(agendaId, "associate-1", "SIM");
        vote(agendaId, "associate-2", "SIM");
        vote(agendaId, "associate-3", "NAO");

        mockMvc.perform(get("/api/v1/agendas/{agendaId}/result", agendaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.agendaId").value(agendaId))
                .andExpect(jsonPath("$.yesVotes").value(2))
                .andExpect(jsonPath("$.noVotes").value(1))
                .andExpect(jsonPath("$.totalVotes").value(3))
                .andExpect(jsonPath("$.result").value("APROVADO"));
    }

    @Test
    void returnsRejectedResultWhenYesVotesAreLessThanOrEqualToNoVotes() throws Exception {
        Long agendaId = createAgenda();
        openSession(agendaId);
        vote(agendaId, "associate-1", "SIM");
        vote(agendaId, "associate-2", "NAO");

        mockMvc.perform(get("/api/v1/agendas/{agendaId}/result", agendaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.yesVotes").value(1))
                .andExpect(jsonPath("$.noVotes").value(1))
                .andExpect(jsonPath("$.totalVotes").value(2))
                .andExpect(jsonPath("$.result").value("REPROVADO"));
    }

    @Test
    void returnsRejectedResultWithZeroTotalsWhenThereAreNoVotes() throws Exception {
        Long agendaId = createAgenda();

        mockMvc.perform(get("/api/v1/agendas/{agendaId}/result", agendaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.yesVotes").value(0))
                .andExpect(jsonPath("$.noVotes").value(0))
                .andExpect(jsonPath("$.totalVotes").value(0))
                .andExpect(jsonPath("$.result").value("REPROVADO"));
    }

    @Test
    void returnsNotFoundForMissingAgenda() throws Exception {
        mockMvc.perform(get("/api/v1/agendas/{agendaId}/result", 999999L))
                .andExpect(status().isNotFound());
    }

    private Long createAgenda() throws Exception {
        String responseBody = mockMvc.perform(post("/api/v1/agendas")
                        .contentType("application/json")
                        .content("""
                                {
                                  "title": "Pauta resultado",
                                  "description": "Descricao"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(responseBody).get("id").asLong();
    }

    private void openSession(Long agendaId) throws Exception {
        mockMvc.perform(post("/api/v1/agendas/{agendaId}/sessions", agendaId)
                        .contentType("application/json")
                        .content("""
                                {
                                  "durationMinutes": 5
                                }
                                """))
                .andExpect(status().isCreated());
    }

    private void vote(Long agendaId, String associateId, String choice) throws Exception {
        mockMvc.perform(post("/api/v1/agendas/{agendaId}/votes", agendaId)
                        .contentType("application/json")
                        .content("""
                                {
                                  "associateId": "%s",
                                  "cpf": "12345678901",
                                  "choice": "%s"
                                }
                                """.formatted(associateId, choice)))
                .andExpect(status().isCreated());
    }
}
