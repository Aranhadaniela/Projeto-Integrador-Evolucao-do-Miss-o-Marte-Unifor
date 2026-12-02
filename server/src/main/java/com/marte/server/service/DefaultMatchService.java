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
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;

@Service
public class DefaultMatchService implements MatchService {

    private final MatchRepository matches;
    private final UserRepository users;
    private final MatchMapper mapper;
    private final Clock clock;

    public DefaultMatchService(MatchRepository matches, UserRepository users, MatchMapper mapper, Clock clock) {
        this.matches = matches;
        this.users = users;
        this.mapper = mapper;
        this.clock = clock;
    }

    @Override
    @Transactional
    public MatchResponse register(AuthenticatedUser player, MatchRequest request) {
        User user = users.findById(player.id())
                .orElseThrow(() -> new UnauthorizedException("usuario do token nao existe"));
        Match match = new Match(user, request.score(), request.durationSeconds(), clock.instant());
        return mapper.toResponse(matches.save(match));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MatchResponse> history(AuthenticatedUser player, int limit) {
        return matches.findByPlayerIdOrderByPlayedAtDesc(player.id(), PageRequest.of(0, limit))
                .stream().map(mapper::toResponse).toList();
    }
}
