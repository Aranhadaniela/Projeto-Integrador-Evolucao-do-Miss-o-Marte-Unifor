package com.marte.server.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record MatchRequest(
        @Min(value = 0, message = "pontuacao nao pode ser negativa")
        @Max(value = 1_000_000_000, message = "pontuacao acima do limite")
        int score,

        @Min(value = 0, message = "duracao nao pode ser negativa")
        @Max(value = 86_400, message = "duracao acima do limite (86400 s)")
        long durationSeconds) {
}
