package com.marte.server.web;

import com.marte.server.security.AuthenticatedUser;
import com.marte.server.service.MatchService;
import com.marte.server.web.dto.MatchRequest;
import com.marte.server.web.dto.MatchResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/matches")
public class MatchController {

    private final MatchService matches;

    public MatchController(MatchService matches) {
        this.matches = matches;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MatchResponse register(@RequestAttribute(AuthInterceptor.USER_ATTRIBUTE) AuthenticatedUser user,
                                  @Valid @RequestBody MatchRequest request) {
        return matches.register(user, request);
    }

    @GetMapping("/me")
    public List<MatchResponse> history(@RequestAttribute(AuthInterceptor.USER_ATTRIBUTE) AuthenticatedUser user,
                                       @RequestParam(defaultValue = "50") @Min(1) @Max(100) int limit) {
        return matches.history(user, limit);
    }
}
