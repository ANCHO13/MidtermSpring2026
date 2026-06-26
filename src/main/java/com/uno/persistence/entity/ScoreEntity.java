package com.uno.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "scores")
public class ScoreEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "round_id", nullable = false)
    private RoundEntity round;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id", nullable = false)
    private PlayerEntity player;

    @Column(name = "points", nullable = false)
    private int points;

    protected ScoreEntity() {
    }

    public ScoreEntity(PlayerEntity player, int points) {
        this.player = player;
        this.points = points;
    }

    void setRound(RoundEntity round) {
        this.round = round;
    }

    public Long getId() {
        return id;
    }

    public RoundEntity getRound() {
        return round;
    }

    public PlayerEntity getPlayer() {
        return player;
    }

    public int getPoints() {
        return points;
    }
}
