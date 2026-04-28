package com.desafiovotacao.api.dto;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.desafiovotacao.domain.VoteChoice;
import jakarta.validation.Valid;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

class DtoValidationMockMvcTests {

    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new ValidationController())
            .build();

    @Test
    void createAgendaRequestRequiresNonBlankTitle() throws Exception {
        mockMvc.perform(post("/dto/agendas")
                        .contentType("application/json")
                        .content("""
                                {
                                  "title": "   ",
                                  "description": "Descricao"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void openSessionRequestAcceptsMissingDuration() throws Exception {
        mockMvc.perform(post("/dto/sessions")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isCreated());
    }

    @Test
    void openSessionRequestRejectsNonPositiveDuration() throws Exception {
        mockMvc.perform(post("/dto/sessions")
                        .contentType("application/json")
                        .content("""
                                {
                                  "durationMinutes": 0
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void openSessionRequestRejectsDurationAboveOneDay() throws Exception {
        mockMvc.perform(post("/dto/sessions")
                        .contentType("application/json")
                        .content("""
                                {
                                  "durationMinutes": 1441
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createVoteRequestRequiresAssociateId() throws Exception {
        mockMvc.perform(post("/dto/votes")
                        .contentType("application/json")
                        .content("""
                                {
                                  "associateId": "",
                                  "cpf": "12345678901",
                                  "choice": "SIM"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createVoteRequestRequiresCpf() throws Exception {
        mockMvc.perform(post("/dto/votes")
                        .contentType("application/json")
                        .content("""
                                {
                                  "associateId": "associate-123",
                                  "cpf": "",
                                  "choice": "SIM"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createVoteRequestRejectsInvalidChoice() throws Exception {
        mockMvc.perform(post("/dto/votes")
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

    @RestController
    private static class ValidationController {

        @PostMapping("/dto/agendas")
        ResponseEntity<AgendaResponse> createAgenda(@Valid @RequestBody CreateAgendaRequest request) {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new AgendaResponse(1L, request.title(), request.description(), OffsetDateTime.now()));
        }

        @PostMapping("/dto/sessions")
        ResponseEntity<VotingSessionResponse> openSession(@Valid @RequestBody OpenSessionRequest request) {
            OffsetDateTime startsAt = OffsetDateTime.now();
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new VotingSessionResponse(1L, 1L, startsAt, startsAt.plusMinutes(1)));
        }

        @PostMapping("/dto/votes")
        ResponseEntity<VoteResponse> vote(@Valid @RequestBody CreateVoteRequest request) {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new VoteResponse(1L, 1L, request.associateId(), VoteChoice.SIM, OffsetDateTime.now()));
        }
    }
}
