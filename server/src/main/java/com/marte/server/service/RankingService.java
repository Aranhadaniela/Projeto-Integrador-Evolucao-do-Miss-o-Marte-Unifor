package com.marte.server.service;

import com.marte.server.web.dto.RankingEntryResponse;

import java.util.List;

public interface RankingService {
    List<RankingEntryResponse> top(int limit);
}
