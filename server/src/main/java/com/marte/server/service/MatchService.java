package com.marte.server.service;

import com.marte.server.security.AuthenticatedUser;
import com.marte.server.web.dto.MatchRequest;
import com.marte.server.web.dto.MatchResponse;

import java.util.List;

public interface MatchService {
    MatchResponse register(AuthenticatedUser player, MatchRequest request);
    List<MatchResponse> history(AuthenticatedUser player, int limit);
}
