package com.marte.server.repository;

import com.marte.server.domain.Match;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MatchRepository extends JpaRepository<Match, Long> {

    List<Match> findByPlayerIdOrderByPlayedAtDesc(Long playerId, Pageable pageable);

    @Query("""
            select new com.marte.server.repository.RankingRow(m.player.username, cast(max(m.score) as int))
            from Match m
            group by m.player.username
            order by max(m.score) desc, m.player.username asc
            """)
    List<RankingRow> findBestScorePerPlayer(Pageable pageable);
}
