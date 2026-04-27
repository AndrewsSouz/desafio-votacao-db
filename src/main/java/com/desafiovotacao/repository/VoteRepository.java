package com.desafiovotacao.repository;

import com.desafiovotacao.domain.Vote;
import com.desafiovotacao.domain.VoteChoice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VoteRepository extends JpaRepository<Vote, Long> {

    boolean existsByAgendaIdAndAssociateId(Long agendaId, String associateId);

    long countByAgendaIdAndChoice(Long agendaId, VoteChoice choice);
}
