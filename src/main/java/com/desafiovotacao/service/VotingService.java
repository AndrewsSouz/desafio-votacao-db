package com.desafiovotacao.service;

import com.desafiovotacao.api.dto.CreateVoteRequest;
import com.desafiovotacao.api.dto.VoteResponse;
import com.desafiovotacao.domain.Agenda;
import com.desafiovotacao.domain.Vote;
import com.desafiovotacao.integration.cpf.CpfEligibilityClient;
import com.desafiovotacao.integration.cpf.CpfEligibilityResult;
import com.desafiovotacao.repository.AgendaRepository;
import com.desafiovotacao.repository.VoteRepository;
import com.desafiovotacao.repository.VotingSessionRepository;
import java.time.OffsetDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class VotingService {

    private static final Logger LOGGER = LoggerFactory.getLogger(VotingService.class);

    private final AgendaRepository agendaRepository;
    private final VotingSessionRepository votingSessionRepository;
    private final VoteRepository voteRepository;
    private final CpfEligibilityClient cpfEligibilityClient;

    public VotingService(
            AgendaRepository agendaRepository,
            VotingSessionRepository votingSessionRepository,
            VoteRepository voteRepository,
            CpfEligibilityClient cpfEligibilityClient
    ) {
        this.agendaRepository = agendaRepository;
        this.votingSessionRepository = votingSessionRepository;
        this.voteRepository = voteRepository;
        this.cpfEligibilityClient = cpfEligibilityClient;
    }

    @Transactional
    public VoteResponse vote(Long agendaId, CreateVoteRequest request) {
        validateCpfEligibility(request.cpf());

        Agenda agenda = agendaRepository.findById(agendaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pauta nao encontrada"));

        OffsetDateTime now = OffsetDateTime.now();
        if (votingSessionRepository.findActiveByAgendaId(agendaId, now).isEmpty()) {
            LOGGER.warn("Vote rejected because voting session is not active agendaId={}", agendaId);
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Nao ha sessao aberta para a pauta");
        }

        if (voteRepository.existsByAgendaIdAndAssociateId(agendaId, request.associateId())) {
            LOGGER.warn(
                    "Vote rejected because associate already voted agendaId={} associateId={}",
                    agendaId,
                    request.associateId()
            );
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Associado ja votou nesta pauta");
        }

        try {
            Vote vote = voteRepository.save(new Vote(agenda, request.associateId(), request.choice(), now));
            LOGGER.info("Vote accepted agendaId={} associateId={}", agendaId, request.associateId());
            return toResponse(vote);
        } catch (DataIntegrityViolationException exception) {
            LOGGER.warn(
                    "Vote rejected by database uniqueness agendaId={} associateId={}",
                    agendaId,
                    request.associateId()
            );
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Associado ja votou nesta pauta", exception);
        }
    }

    private void validateCpfEligibility(String cpf) {
        CpfEligibilityResult result = cpfEligibilityClient.check(cpf);
        if (result == CpfEligibilityResult.INVALID) {
            LOGGER.warn("Vote rejected because CPF is invalid");
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "CPF nao encontrado");
        }

        if (result == CpfEligibilityResult.UNABLE_TO_VOTE) {
            LOGGER.warn("Vote rejected because CPF is unable to vote");
            throw new ResponseStatusException(HttpStatus.CONFLICT, "CPF nao habilitado para votar");
        }
    }

    private VoteResponse toResponse(Vote vote) {
        return new VoteResponse(
                vote.getId(),
                vote.getAgenda().getId(),
                vote.getAssociateId(),
                vote.getChoice(),
                vote.getCreatedAt()
        );
    }
}
