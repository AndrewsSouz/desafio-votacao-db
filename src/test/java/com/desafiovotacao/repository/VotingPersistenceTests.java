package com.desafiovotacao.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.desafiovotacao.domain.Agenda;
import com.desafiovotacao.domain.Vote;
import com.desafiovotacao.domain.VoteChoice;
import com.desafiovotacao.domain.VotingSession;
import java.util.ArrayList;
import java.util.List;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

@DataJpaTest
class VotingPersistenceTests {

    @Autowired
    private AgendaRepository agendaRepository;

    @Autowired
    private VotingSessionRepository votingSessionRepository;

    @Autowired
    private VoteRepository voteRepository;

    @Test
    void persistsAgendaSessionAndVote() {
        Agenda agenda = agendaRepository.save(new Agenda(
                "Aprovar prestacao de contas",
                "Votacao da prestacao de contas anual"
        ));
        VotingSession session = votingSessionRepository.save(new VotingSession(
                agenda,
                OffsetDateTime.parse("2026-04-24T19:30:00-03:00"),
                OffsetDateTime.parse("2026-04-24T19:35:00-03:00")
        ));
        Vote vote = voteRepository.save(new Vote(
                agenda,
                "associate-123",
                VoteChoice.SIM,
                OffsetDateTime.parse("2026-04-24T19:31:00-03:00")
        ));

        assertThat(agenda.getId()).isNotNull();
        assertThat(session.getId()).isNotNull();
        assertThat(vote.getId()).isNotNull();
        assertThat(vote.getChoice()).isEqualTo(VoteChoice.SIM);
    }

    @Test
    void preventsDuplicateVoteByAgendaAndAssociate() {
        Agenda agenda = agendaRepository.save(new Agenda("Pauta unica", null));
        voteRepository.saveAndFlush(new Vote(agenda, "associate-123", VoteChoice.SIM, OffsetDateTime.now()));

        Vote duplicateVote = new Vote(agenda, "associate-123", VoteChoice.NAO, OffsetDateTime.now());

        assertThatThrownBy(() -> voteRepository.saveAndFlush(duplicateVote))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void findsActiveSessionForAgendaAtCurrentTime() {
        Agenda agenda = agendaRepository.save(new Agenda("Pauta com sessao", null));
        OffsetDateTime now = OffsetDateTime.parse("2026-04-24T19:32:00-03:00");
        votingSessionRepository.save(new VotingSession(
                agenda,
                now.minusMinutes(5),
                now.minusMinutes(1)
        ));
        VotingSession activeSession = votingSessionRepository.save(new VotingSession(
                agenda,
                now.minusMinutes(1),
                now.plusMinutes(1)
        ));

        assertThat(votingSessionRepository.findActiveByAgendaId(agenda.getId(), now))
                .contains(activeSession);
    }

    @Test
    void doesNotFindActiveSessionWhenCurrentTimeIsEqualToEndTime() {
        Agenda agenda = agendaRepository.save(new Agenda("Pauta encerrada", null));
        OffsetDateTime endsAt = OffsetDateTime.parse("2026-04-24T19:35:00-03:00");
        votingSessionRepository.save(new VotingSession(
                agenda,
                endsAt.minusMinutes(5),
                endsAt
        ));

        assertThat(votingSessionRepository.findActiveByAgendaId(agenda.getId(), endsAt))
                .isEmpty();
    }

    @Test
    void countsVotesByAgendaAndChoice() {
        Agenda agenda = agendaRepository.save(new Agenda("Pauta com votos", null));
        voteRepository.save(new Vote(agenda, "associate-1", VoteChoice.SIM, OffsetDateTime.now()));
        voteRepository.save(new Vote(agenda, "associate-2", VoteChoice.SIM, OffsetDateTime.now()));
        voteRepository.save(new Vote(agenda, "associate-3", VoteChoice.NAO, OffsetDateTime.now()));

        assertThat(voteRepository.countByAgendaIdAndChoice(agenda.getId(), VoteChoice.SIM)).isEqualTo(2);
        assertThat(voteRepository.countByAgendaIdAndChoice(agenda.getId(), VoteChoice.NAO)).isEqualTo(1);
        assertThat(voteRepository.existsByAgendaIdAndAssociateId(agenda.getId(), "associate-1")).isTrue();
    }

    @Test
    void countsHighVolumeVotesByAgendaAndChoiceInDatabase() {
        Agenda agenda = agendaRepository.save(new Agenda("Pauta com alto volume", null));
        OffsetDateTime createdAt = OffsetDateTime.parse("2026-04-24T19:31:00-03:00");
        List<Vote> votes = new ArrayList<>();

        for (int index = 0; index < 1_000; index++) {
            VoteChoice choice = index < 650 ? VoteChoice.SIM : VoteChoice.NAO;
            votes.add(new Vote(agenda, "associate-" + index, choice, createdAt));
        }

        voteRepository.saveAllAndFlush(votes);

        assertThat(voteRepository.countByAgendaIdAndChoice(agenda.getId(), VoteChoice.SIM)).isEqualTo(650);
        assertThat(voteRepository.countByAgendaIdAndChoice(agenda.getId(), VoteChoice.NAO)).isEqualTo(350);
    }
}
