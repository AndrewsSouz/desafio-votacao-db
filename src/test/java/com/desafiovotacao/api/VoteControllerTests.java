package com.desafiovotacao.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.desafiovotacao.domain.Agenda;
import com.desafiovotacao.domain.VotingSession;
import com.desafiovotacao.repository.AgendaRepository;
import com.desafiovotacao.repository.VoteRepository;
import com.desafiovotacao.repository.VotingSessionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class VoteControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AgendaRepository agendaRepository;

    @Autowired
    private VotingSessionRepository votingSessionRepository;

    @Autowired
    private VoteRepository voteRepository;

    @BeforeEach
    void setUp() {
        voteRepository.deleteAll();
        votingSessionRepository.deleteAll();
        agendaRepository.deleteAll();
    }

    @Test
    void registersValidVoteDuringActiveSession() throws Exception {
        Long agendaId = createAgenda();
        openSession(agendaId);

        mockMvc.perform(post("/api/v1/agendas/{agendaId}/votes", agendaId)
                        .contentType("application/json")
                        .content("""
                                {
                                  "associateId": "associate-123",
                                  "cpf": "12345678901",
                                  "choice": "SIM"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.agendaId").value(agendaId))
                .andExpect(jsonPath("$.associateId").value("associate-123"))
                .andExpect(jsonPath("$.choice").value("SIM"))
                .andExpect(jsonPath("$.cpf").doesNotExist())
                .andExpect(jsonPath("$.createdAt", notNullValue()));

        assertThat(voteRepository.count()).isEqualTo(1);
    }

    @Test
    void registersNoVoteDuringActiveSession() throws Exception {
        Long agendaId = createAgenda();
        openSession(agendaId);

        mockMvc.perform(post("/api/v1/agendas/{agendaId}/votes", agendaId)
                        .contentType("application/json")
                        .content("""
                                {
                                  "associateId": "associate-456",
                                  "cpf": "12345678901",
                                  "choice": "NAO"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.agendaId").value(agendaId))
                .andExpect(jsonPath("$.associateId").value("associate-456"))
                .andExpect(jsonPath("$.choice").value("NAO"))
                .andExpect(jsonPath("$.cpf").doesNotExist())
                .andExpect(jsonPath("$.createdAt", notNullValue()));
    }

    @Test
    void rejectsInvalidChoice() throws Exception {
        Long agendaId = createAgenda();
        openSession(agendaId);

        mockMvc.perform(post("/api/v1/agendas/{agendaId}/votes", agendaId)
                        .contentType("application/json")
                        .content("""
                                {
                                  "associateId": "associate-123",
                                  "cpf": "12345678901",
                                  "choice": "TALVEZ"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsInvalidCpf() throws Exception {
        Long agendaId = createAgenda();
        openSession(agendaId);

        mockMvc.perform(post("/api/v1/agendas/{agendaId}/votes", agendaId)
                        .contentType("application/json")
                        .content("""
                                {
                                  "associateId": "associate-123",
                                  "cpf": "123",
                                  "choice": "SIM"
                                }
                                """))
                .andExpect(status().isNotFound());

        assertThat(voteRepository.count()).isZero();
    }

    @Test
    void rejectsCpfUnableToVote() throws Exception {
        Long agendaId = createAgenda();
        openSession(agendaId);

        mockMvc.perform(post("/api/v1/agendas/{agendaId}/votes", agendaId)
                        .contentType("application/json")
                        .content("""
                                {
                                  "associateId": "associate-123",
                                  "cpf": "12345678900",
                                  "choice": "SIM"
                                }
                """))
                .andExpect(status().isConflict());

        assertThat(voteRepository.count()).isZero();
    }

    @Test
    void rejectsVoteWithoutActiveSession() throws Exception {
        Long agendaId = createAgenda();

        mockMvc.perform(post("/api/v1/agendas/{agendaId}/votes", agendaId)
                        .contentType("application/json")
                        .content("""
                                {
                                  "associateId": "associate-123",
                                  "cpf": "12345678901",
                                  "choice": "SIM"
                                }
                                """))
                .andExpect(status().isConflict());

        assertThat(voteRepository.count()).isZero();
    }

    @Test
    void rejectsVoteWithExpiredSession() throws Exception {
        Agenda agenda = agendaRepository.save(new Agenda("Pauta expirada", null));
        OffsetDateTime now = OffsetDateTime.now();
        votingSessionRepository.save(new VotingSession(agenda, now.minusMinutes(5), now.minusMinutes(1)));

        mockMvc.perform(post("/api/v1/agendas/{agendaId}/votes", agenda.getId())
                        .contentType("application/json")
                        .content("""
                                {
                                  "associateId": "associate-123",
                                  "cpf": "12345678901",
                                  "choice": "SIM"
                                }
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsDuplicateVote() throws Exception {
        Long agendaId = createAgenda();
        openSession(agendaId);
        String vote = """
                {
                  "associateId": "associate-123",
                  "cpf": "12345678901",
                  "choice": "SIM"
                }
                """;

        mockMvc.perform(post("/api/v1/agendas/{agendaId}/votes", agendaId)
                        .contentType("application/json")
                        .content(vote))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/agendas/{agendaId}/votes", agendaId)
                        .contentType("application/json")
                        .content(vote))
                .andExpect(status().isConflict());
    }

    private Long createAgenda() throws Exception {
        String responseBody = mockMvc.perform(post("/api/v1/agendas")
                        .contentType("application/json")
                        .content("""
                                {
                                  "title": "Pauta para voto",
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
}
