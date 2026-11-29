package com.marte.server.repository;

/** Projecao de consulta: melhor pontuacao de um jogador. */
public record RankingRow(String username, int bestScore) {
}
