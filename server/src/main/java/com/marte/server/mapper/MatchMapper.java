package com.marte.server.mapper;

import com.marte.server.domain.Match;
import com.marte.server.web.dto.MatchResponse;
import org.springframework.stereotype.Component;

@Component
public class MatchMapper {
    public MatchResponse toResponse(Match m) {
        return new MatchResponse(m.getId(), m.getScore(), m.getDurationSeconds(), m.getPlayedAt());
    }
}
