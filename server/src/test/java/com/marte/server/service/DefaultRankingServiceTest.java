package com.marte.server.service;

import com.marte.server.ranking.BestScorePerPlayerRanking;
import com.marte.server.repository.MatchRepository;
import com.marte.server.repository.RankingRow;
import com.marte.server.web.dto.RankingEntryResponse;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DefaultRankingServiceTest {

    @Test
    void delegaParaAEstrategiaInjetada() {
        var service = new DefaultRankingService(limit -> List.of(new RankingEntryResponse(1, "x", 9)));
        assertEquals("x", service.top(5).get(0).username());
    }

    @Test
    void estrategiaNumeraPosicoesNaOrdemRecebida() {
        MatchRepository repo = mock(MatchRepository.class);
        when(repo.findBestScorePerPlayer(any(Pageable.class)))
                .thenReturn(List.of(new RankingRow("ana", 90), new RankingRow("bia", 80)));
        List<RankingEntryResponse> r = new BestScorePerPlayerRanking(repo).top(10);
        assertEquals(List.of(new RankingEntryResponse(1, "ana", 90), new RankingEntryResponse(2, "bia", 80)), r);
    }
}
