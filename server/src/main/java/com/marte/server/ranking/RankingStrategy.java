package com.marte.server.ranking;

import com.marte.server.web.dto.RankingEntryResponse;

import java.util.List;

/** Ponto de variacao: como o ranking global e calculado. */
public interface RankingStrategy {
    List<RankingEntryResponse> top(int limit);
}
