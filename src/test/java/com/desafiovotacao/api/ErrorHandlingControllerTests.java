package com.desafiovotacao.api;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.desafiovotacao.api.error.GlobalExceptionHandler;
import com.desafiovotacao.repository.AgendaRepository;
import com.desafiovotacao.repository.VoteRepository;
import com.desafiovotacao.repository.VotingSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootTest
@AutoConfigureMockMvc
class ErrorHandlingControllerTests {

    @Autowired
    private MockMvc mockMvc;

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
    void returnsStandardErrorForValidationFailure() throws Exception {
        mockMvc.perform(post("/api/v1/agendas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "   ",
                                  "description": "Descricao"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp", notNullValue()))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Titulo da pauta e obrigatorio"))
                .andExpect(jsonPath("$.path").value("/api/v1/agendas"));
    }

    @Test
    void returnsStandardErrorForNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/agendas/{agendaId}", 999999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.timestamp", notNullValue()))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Pauta nao encontrada"))
                .andExpect(jsonPath("$.path").value("/api/v1/agendas/999999"));
    }

    @Test
    void returnsStandardErrorForBusinessConflict() throws Exception {
        Long agendaId = createAgenda();

        mockMvc.perform(post("/api/v1/agendas/{agendaId}/votes", agendaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "associateId": "associate-123",
                                  "cpf": "12345678901",
                                  "choice": "SIM"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.timestamp", notNullValue()))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Nao ha sessao aberta para a pauta"))
                .andExpect(jsonPath("$.path").value("/api/v1/agendas/" + agendaId + "/votes"));
    }

    @Test
    void returnsStandardErrorForUnreadableRequestBody() throws Exception {
        Long agendaId = createAgenda();

        mockMvc.perform(post("/api/v1/agendas/{agendaId}/votes", agendaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "associateId": "associate-123",
                                  "cpf": "12345678901",
                                  "choice": "TALVEZ"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp", notNullValue()))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Requisicao invalida"))
                .andExpect(jsonPath("$.path").value("/api/v1/agendas/" + agendaId + "/votes"));
    }

    @Test
    void returnsStandardErrorForUnexpectedException() throws Exception {
        MockMvc standaloneMockMvc = MockMvcBuilders
                .standaloneSetup(new UnexpectedErrorController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        standaloneMockMvc.perform(get("/boom"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.timestamp", notNullValue()))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error").value("Internal Server Error"))
                .andExpect(jsonPath("$.message").value("Erro interno inesperado"))
                .andExpect(jsonPath("$.path").value("/boom"));
    }

    private Long createAgenda() throws Exception {
        String responseBody = mockMvc.perform(post("/api/v1/agendas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Pauta erro",
                                  "description": "Descricao"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Number agendaId = com.jayway.jsonpath.JsonPath.read(responseBody, "$.id");
        return agendaId.longValue();
    }

    @RestController
    private static class UnexpectedErrorController {

        @GetMapping("/boom")
        void boom() {
            throw new IllegalStateException("boom");
        }
    }
}
