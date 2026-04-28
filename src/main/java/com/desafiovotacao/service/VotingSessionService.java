package com.desafiovotacao.service;

import com.desafiovotacao.api.dto.OpenSessionRequest;
import com.desafiovotacao.api.dto.VotingSessionResponse;
import com.desafiovotacao.domain.Agenda;
import com.desafiovotacao.domain.VotingSession;
import com.desafiovotacao.repository.AgendaRepository;
import com.desafiovotacao.repository.VotingSessionRepository;
import java.time.OffsetDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Slf4j
@RequiredArgsConstructor
public class VotingSessionService {

    private static final int DEFAULT_DURATION_MINUTES = 1;

    private final AgendaRepository agendaRepository;
    private final VotingSessionRepository votingSessionRepository;

    @Transactional
    public VotingSessionResponse open(Long agendaId, OpenSessionRequest request) {
        Agenda agenda = agendaRepository.findById(agendaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pauta nao encontrada"));

        OffsetDateTime startsAt = OffsetDateTime.now();
        votingSessionRepository.findActiveByAgendaId(agendaId, startsAt)
                .ifPresent(session -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Ja existe sessao ativa para a pauta");
                });

        int durationMinutes = request.durationMinutes() == null
                ? DEFAULT_DURATION_MINUTES
                : request.durationMinutes();
        VotingSession session = votingSessionRepository.save(new VotingSession(
                agenda,
                startsAt,
                startsAt.plusMinutes(durationMinutes)
        ));

        log.info(
                "Voting session opened agendaId={} startsAt={} endsAt={}",
                agendaId,
                session.getStartsAt(),
                session.getEndsAt()
        );
        return toResponse(session);
    }

    private VotingSessionResponse toResponse(VotingSession session) {
        return new VotingSessionResponse(
                session.getId(),
                session.getAgenda().getId(),
                session.getStartsAt(),
                session.getEndsAt()
        );
    }
}
