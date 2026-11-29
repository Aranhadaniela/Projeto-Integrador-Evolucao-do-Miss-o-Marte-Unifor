package com.marte.server.service;

import com.marte.server.domain.Match;
import com.marte.server.domain.User;
import com.marte.server.mapper.MatchMapper;
import com.marte.server.repository.MatchRepository;
import com.marte.server.repository.UserRepository;
import com.marte.server.security.AuthenticatedUser;
import com.marte.server.web.dto.MatchRequest;
import com.marte.server.web.dto.MatchResponse;
import com.marte.server.web.error.UnauthorizedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class DefaultMatchServiceTest {

    private MatchRepository matches;
    private UserRepository users;
    private DefaultMatchService service;
    private final AuthenticatedUser ana = new AuthenticatedUser(1, "ana");

    @BeforeEach
    void setUp() {
        matches = mock(MatchRepository.class);
        users = mock(UserRepository.class);
        Clock clock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
        service = new DefaultMatchService(matches, users, new MatchMapper(), clock);
    }

    @Test
    void criaPartidaParaOJogadorAutenticado() {
        User user = new User("ana", "h", Instant.now());
        when(users.findById(1L)).thenReturn(Optional.of(user));
        when(matches.save(any(Match.class))).thenAnswer(i -> i.getArgument(0));

        MatchResponse r = service.register(ana, new MatchRequest(120, 45));

        assertEquals(120, r.score());
        assertEquals(45, r.durationSeconds());
        assertEquals(Instant.parse("2026-01-01T00:00:00Z"), r.playedAt());
        verify(matches).save(argThat(m -> m.getPlayer() == user));
    }

    @Test
    void usuarioInexistenteNoTokenEhNaoAutorizado() {
        when(users.findById(1L)).thenReturn(Optional.empty());
        assertThrows(UnauthorizedException.class, () -> service.register(ana, new MatchRequest(1, 1)));
    }

    @Test
    void historicoConsultaSomenteOsDadosDoJogador() {
        when(matches.findByPlayerIdOrderByPlayedAtDesc(eq(1L), any(Pageable.class)))
                .thenReturn(List.of(new Match(new User("ana", "h", Instant.now()), 5, 6, Instant.now())));
        List<MatchResponse> h = service.history(ana, 10);
        assertEquals(1, h.size());
        verify(matches).findByPlayerIdOrderByPlayedAtDesc(eq(1L), any(Pageable.class));
    }
}
