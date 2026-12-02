package com.marte.server.web;

import com.marte.server.service.RankingService;
import com.marte.server.web.dto.RankingEntryResponse;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/ranking")
public class RankingController {

    private final RankingService ranking;

    public RankingController(RankingService ranking) {
        this.ranking = ranking;
    }

    @GetMapping
    public List<RankingEntryResponse> top(@RequestParam(defaultValue = "10") @Min(1) @Max(100) int limit) {
        return ranking.top(limit);
    }
}
