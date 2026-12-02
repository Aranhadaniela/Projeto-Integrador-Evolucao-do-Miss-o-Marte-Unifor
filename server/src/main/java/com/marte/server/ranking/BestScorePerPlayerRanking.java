package com.marte.server.ranking;

import com.marte.server.repository.MatchRepository;
import com.marte.server.repository.RankingRow;
import com.marte.server.web.dto.RankingEntryResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/** Um registro por jogador, com a melhor pontuacao; desempate pelo nome. */
@Component
public class BestScorePerPlayerRanking implements RankingStrategy {

    private final MatchRepository matches;

    public BestScorePerPlayerRanking(MatchRepository matches) {
        this.matches = matches;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RankingEntryResponse> top(int limit) {
        List<RankingRow> rows = matches.findBestScorePerPlayer(PageRequest.of(0, limit));
        List<RankingEntryResponse> result = new ArrayList<>(rows.size());
        for (int i = 0; i < rows.size(); i++) {
            result.add(new RankingEntryResponse(i + 1, rows.get(i).username(), rows.get(i).bestScore()));
        }
        return result;
    }
}
