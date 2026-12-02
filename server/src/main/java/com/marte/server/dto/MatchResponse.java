package com.marte.server.dto;

import java.time.Instant;

public record MatchResponse(Long id, int score, long durationSeconds, Instant playedAt) {
}
