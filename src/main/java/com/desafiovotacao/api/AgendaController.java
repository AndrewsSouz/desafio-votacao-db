package com.desafiovotacao.api;

import com.desafiovotacao.api.dto.AgendaResponse;
import com.desafiovotacao.api.dto.CreateAgendaRequest;
import com.desafiovotacao.api.dto.CreateVoteRequest;
import com.desafiovotacao.api.dto.OpenSessionRequest;
import com.desafiovotacao.api.dto.ResultResponse;
import com.desafiovotacao.api.dto.VoteResponse;
import com.desafiovotacao.api.dto.VotingSessionResponse;
import com.desafiovotacao.service.AgendaService;
import com.desafiovotacao.service.ResultService;
import com.desafiovotacao.service.VotingService;
import com.desafiovotacao.service.VotingSessionService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/agendas")
public class AgendaController {

    private final AgendaService agendaService;
    private final VotingSessionService votingSessionService;
    private final VotingService votingService;
    private final ResultService resultService;

    public AgendaController(
            AgendaService agendaService,
            VotingSessionService votingSessionService,
            VotingService votingService,
            ResultService resultService
    ) {
        this.agendaService = agendaService;
        this.votingSessionService = votingSessionService;
        this.votingService = votingService;
        this.resultService = resultService;
    }

    @PostMapping
    public ResponseEntity<AgendaResponse> create(@Valid @RequestBody CreateAgendaRequest request) {
        AgendaResponse response = agendaService.create(request);
        return ResponseEntity
                .created(URI.create("/api/v1/agendas/" + response.id()))
                .body(response);
    }

    @GetMapping("/{agendaId}")
    public ResponseEntity<AgendaResponse> getById(@PathVariable Long agendaId) {
        return ResponseEntity.ok(agendaService.getById(agendaId));
    }

    @PostMapping("/{agendaId}/sessions")
    public ResponseEntity<VotingSessionResponse> openSession(
            @PathVariable Long agendaId,
            @Valid @RequestBody OpenSessionRequest request
    ) {
        VotingSessionResponse response = votingSessionService.open(agendaId, request);
        return ResponseEntity
                .created(URI.create("/api/v1/agendas/" + agendaId + "/sessions/" + response.id()))
                .body(response);
    }

    @PostMapping("/{agendaId}/votes")
    public ResponseEntity<VoteResponse> vote(
            @PathVariable Long agendaId,
            @Valid @RequestBody CreateVoteRequest request
    ) {
        VoteResponse response = votingService.vote(agendaId, request);
        return ResponseEntity
                .created(URI.create("/api/v1/agendas/" + agendaId + "/votes/" + response.id()))
                .body(response);
    }

    @GetMapping("/{agendaId}/result")
    public ResponseEntity<ResultResponse> getResult(@PathVariable Long agendaId) {
        return ResponseEntity.ok(resultService.getResult(agendaId));
    }
}
