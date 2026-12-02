package com.marte.api;

public record MatchRecord(long id, int score, long durationSeconds, String playedAt) {
}
