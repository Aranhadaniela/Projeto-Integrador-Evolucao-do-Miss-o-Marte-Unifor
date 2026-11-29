package com.marte.server.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "matches", indexes = @Index(name = "idx_match_player", columnList = "player_id"))
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id", nullable = false)
    private User player;

    @Column(nullable = false)
    private int score;

    @Column(nullable = false)
    private long durationSeconds;

    @Column(nullable = false, updatable = false)
    private Instant playedAt;

    protected Match() {
    }

    public Match(User player, int score, long durationSeconds, Instant playedAt) {
        this.player = player;
        this.score = score;
        this.durationSeconds = durationSeconds;
        this.playedAt = playedAt;
    }

    public Long getId() { return id; }
    public User getPlayer() { return player; }
    public int getScore() { return score; }
    public long getDurationSeconds() { return durationSeconds; }
    public Instant getPlayedAt() { return playedAt; }
}
