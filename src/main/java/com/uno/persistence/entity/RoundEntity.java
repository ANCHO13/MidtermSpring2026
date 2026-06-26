package com.uno.persistence.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "rounds")
public class RoundEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "game_id", nullable = false)
    private GameEntity game;

    @Column(name = "round_number", nullable = false)
    private int roundNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "winner_id")
    private PlayerEntity winner;

    @Column(name = "ended_at", nullable = false)
    private Instant endedAt;

    @OneToMany(mappedBy = "round", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ScoreEntity> scores = new ArrayList<>();

    protected RoundEntity() {
    }

    public RoundEntity(int roundNumber, PlayerEntity winner, Instant endedAt) {
        this.roundNumber = roundNumber;
        this.winner = winner;
        this.endedAt = endedAt;
    }

    void setGame(GameEntity game) {
        this.game = game;
    }

    public void addScore(ScoreEntity score) {
        score.setRound(this);
        scores.add(score);
    }

    public Long getId() {
        return id;
    }

    public GameEntity getGame() {
        return game;
    }

    public int getRoundNumber() {
        return roundNumber;
    }

    public PlayerEntity getWinner() {
        return winner;
    }

    public Instant getEndedAt() {
        return endedAt;
    }

    public List<ScoreEntity> getScores() {
        return scores;
    }
}
