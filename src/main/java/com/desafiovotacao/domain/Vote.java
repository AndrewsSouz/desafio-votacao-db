package com.desafiovotacao.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.OffsetDateTime;

@Entity
@Table(
        name = "votes",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_votes_agenda_associate",
                columnNames = {"agenda_id", "associate_id"}
        ),
        indexes = {
                @Index(name = "idx_votes_agenda", columnList = "agenda_id"),
                @Index(name = "idx_votes_agenda_choice", columnList = "agenda_id, choice")
        }
)
public class Vote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agenda_id", nullable = false)
    private Agenda agenda;

    @Column(name = "associate_id", nullable = false)
    private String associateId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VoteChoice choice;

    @Column(nullable = false)
    private OffsetDateTime createdAt;

    protected Vote() {
    }

    public Vote(Agenda agenda, String associateId, VoteChoice choice, OffsetDateTime createdAt) {
        this.agenda = agenda;
        this.associateId = associateId;
        this.choice = choice;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Agenda getAgenda() {
        return agenda;
    }

    public String getAssociateId() {
        return associateId;
    }

    public VoteChoice getChoice() {
        return choice;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
