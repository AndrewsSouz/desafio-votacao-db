package com.desafiovotacao.api;

import com.desafiovotacao.api.dto.AgendaResponse;
import com.desafiovotacao.api.dto.CreateAgendaRequest;
import com.desafiovotacao.api.dto.CreateVoteRequest;
import com.desafiovotacao.api.dto.ErrorResponse;
import com.desafiovotacao.api.dto.OpenSessionRequest;
import com.desafiovotacao.api.dto.ResultResponse;
import com.desafiovotacao.api.dto.VoteResponse;
import com.desafiovotacao.api.dto.VotingSessionResponse;
import com.desafiovotacao.service.AgendaService;
import com.desafiovotacao.service.ResultService;
import com.desafiovotacao.service.VotingService;
import com.desafiovotacao.service.VotingSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Agendas")
@ApiResponses({
        @ApiResponse(
                responseCode = "400",
                description = "Requisicao invalida",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @ApiResponse(
                responseCode = "404",
                description = "Recurso nao encontrado",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @ApiResponse(
                responseCode = "409",
                description = "Regra de negocio violada",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        ),
        @ApiResponse(
                responseCode = "500",
                description = "Erro interno inesperado",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))
        )
})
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
    @Operation(
            summary = "Criar pauta",
            description = "Cadastra uma nova pauta para receber uma sessao de votacao."
    )
    public ResponseEntity<AgendaResponse> create(@Valid @RequestBody CreateAgendaRequest request) {
        AgendaResponse response = agendaService.create(request);
        return ResponseEntity
                .created(URI.create("/api/v1/agendas/" + response.id()))
                .body(response);
    }

    @GetMapping("/{agendaId}")
    @Operation(
            summary = "Consultar pauta",
            description = "Retorna os dados de uma pauta existente pelo identificador."
    )
    public ResponseEntity<AgendaResponse> getById(@PathVariable Long agendaId) {
        return ResponseEntity.ok(agendaService.getById(agendaId));
    }

    @PostMapping("/{agendaId}/sessions")
    @Operation(
            summary = "Abrir sessao de votacao",
            description = "Abre uma sessao para a pauta com duracao informada ou duracao default de 1 minuto."
    )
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
    @Operation(
            summary = "Registrar voto",
            description = "Registra um voto SIM ou NAO de um associado durante uma sessao aberta."
    )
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
    @Operation(
            summary = "Consultar resultado",
            description = "Retorna os totais de votos SIM, NAO, total geral e o resultado final da pauta."
    )
    public ResponseEntity<ResultResponse> getResult(@PathVariable Long agendaId) {
        return ResponseEntity.ok(resultService.getResult(agendaId));
    }
}
