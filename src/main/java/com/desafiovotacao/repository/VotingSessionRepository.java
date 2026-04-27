package com.desafiovotacao.repository;

import com.desafiovotacao.domain.VotingSession;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VotingSessionRepository extends JpaRepository<VotingSession, Long> {

    @Query("""
            select session
            from VotingSession session
            where session.agenda.id = :agendaId
              and session.startsAt <= :now
              and session.endsAt > :now
            """)
    Optional<VotingSession> findActiveByAgendaId(@Param("agendaId") Long agendaId, @Param("now") OffsetDateTime now);
}
