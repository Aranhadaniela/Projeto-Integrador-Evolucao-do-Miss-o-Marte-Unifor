package com.marte.server.service;

import com.marte.server.ranking.RankingStrategy;
import com.marte.server.web.dto.RankingEntryResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DefaultRankingService implements RankingService {

    private final RankingStrategy strategy;

    public DefaultRankingService(RankingStrategy strategy) {
        this.strategy = strategy;
    }

    @Override
    public List<RankingEntryResponse> top(int limit) {
        return strategy.top(limit);
    }
}
