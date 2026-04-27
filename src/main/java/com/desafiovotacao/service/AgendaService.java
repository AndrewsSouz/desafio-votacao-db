package com.desafiovotacao.service;

import com.desafiovotacao.api.dto.AgendaResponse;
import com.desafiovotacao.api.dto.CreateAgendaRequest;
import com.desafiovotacao.domain.Agenda;
import com.desafiovotacao.repository.AgendaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class AgendaService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AgendaService.class);

    private final AgendaRepository agendaRepository;

    public AgendaService(AgendaRepository agendaRepository) {
        this.agendaRepository = agendaRepository;
    }

    @Transactional
    public AgendaResponse create(CreateAgendaRequest request) {
        Agenda agenda = agendaRepository.save(new Agenda(request.title(), request.description()));
        LOGGER.info("Agenda created agendaId={}", agenda.getId());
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
