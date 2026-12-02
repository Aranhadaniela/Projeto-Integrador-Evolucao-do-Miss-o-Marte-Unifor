package com.marte.server.repository;

import com.marte.server.domain.Match;
import com.marte.server.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = "spring.datasource.url=jdbc:h2:mem:repo;DB_CLOSE_DELAY=-1")
class RepositoryTest {

    @Autowired UserRepository users;
    @Autowired MatchRepository matches;

    private User newUser(String name) {
        return users.saveAndFlush(new User(name, "hash", Instant.now()));
    }

    @Test
    void persisteUsuarioEBuscaPorNome() {
        newUser("ana");
        assertTrue(users.findByUsername("ana").isPresent());
        assertTrue(users.existsByUsername("ana"));
        assertFalse(users.existsByUsername("bia"));
    }

    @Test
    void nomeDeUsuarioDeveSerUnico() {
        newUser("ana");
        assertThrows(DataIntegrityViolationException.class, () -> newUser("ana"));
    }

    @Test
    void consultaPartidasPorJogador() {
        User ana = newUser("ana");
        User bia = newUser("bia");
        matches.save(new Match(ana, 10, 30, Instant.parse("2026-01-01T10:00:00Z")));
        matches.save(new Match(ana, 20, 40, Instant.parse("2026-01-02T10:00:00Z")));
        matches.save(new Match(bia, 99, 50, Instant.parse("2026-01-03T10:00:00Z")));

        List<Match> historico = matches.findByPlayerIdOrderByPlayedAtDesc(ana.getId(), PageRequest.of(0, 10));

        assertEquals(2, historico.size());
        assertEquals(20, historico.get(0).getScore());
        assertTrue(historico.stream().allMatch(m -> m.getPlayer().getId().equals(ana.getId())));
    }

    @Test
    void rankingUsaMelhorPontuacaoPorJogadorEmOrdemDecrescente() {
        User ana = newUser("ana");
        User bia = newUser("bia");
        matches.save(new Match(ana, 10, 30, Instant.now()));
        matches.save(new Match(ana, 70, 30, Instant.now()));
        matches.save(new Match(bia, 50, 30, Instant.now()));

        List<RankingRow> rank = matches.findBestScorePerPlayer(PageRequest.of(0, 10));

        assertEquals(List.of(new RankingRow("ana", 70), new RankingRow("bia", 50)), rank);
    }
}
