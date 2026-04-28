package com.desafiovotacao.service;

import com.desafiovotacao.api.dto.ResultResponse;
import com.desafiovotacao.api.dto.VotingResult;
import com.desafiovotacao.domain.VoteChoice;
import com.desafiovotacao.repository.AgendaRepository;
import com.desafiovotacao.repository.VoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ResultService {

    private final AgendaRepository agendaRepository;
    private final VoteRepository voteRepository;

    @Transactional(readOnly = true)
    public ResultResponse getResult(Long agendaId) {
        if (!agendaRepository.existsById(agendaId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pauta nao encontrada");
        }

        long yesVotes = voteRepository.countByAgendaIdAndChoice(agendaId, VoteChoice.SIM);
        long noVotes = voteRepository.countByAgendaIdAndChoice(agendaId, VoteChoice.NAO);
        VotingResult result = yesVotes > noVotes ? VotingResult.APROVADO : VotingResult.REPROVADO;

        return new ResultResponse(
                agendaId,
                yesVotes,
                noVotes,
                yesVotes + noVotes,
                result
        );
    }
}
