package com.desafiovotacao.service;

import com.desafiovotacao.api.dto.AgendaResponse;
import com.desafiovotacao.api.dto.CreateAgendaRequest;
import com.desafiovotacao.domain.Agenda;
import com.desafiovotacao.repository.AgendaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Slf4j
@RequiredArgsConstructor
public class AgendaService {

    private final AgendaRepository agendaRepository;

    @Transactional
    public AgendaResponse create(CreateAgendaRequest request) {
        Agenda agenda = agendaRepository.save(new Agenda(request.title(), request.description()));
        log.info("Agenda created agendaId={}", agenda.getId());
        return toResponse(agenda);
    }

    @Transactional(readOnly = true)
    public AgendaResponse getById(Long agendaId) {
        return agendaRepository.findById(agendaId)
                .map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pauta nao encontrada"));
    }

    private AgendaResponse toResponse(Agenda agenda) {
        return new AgendaResponse(
                agenda.getId(),
                agenda.getTitle(),
                agenda.getDescription(),
                agenda.getCreatedAt()
        );
    }
}
