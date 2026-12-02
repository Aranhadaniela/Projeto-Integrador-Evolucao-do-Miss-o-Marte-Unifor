package com.marte.server.service;

import com.marte.server.security.AuthenticatedUser;
import com.marte.server.security.TokenService;

import java.util.Optional;

/** Dubla deterministica: respeita o contrato de TokenService sem relogio nem segredo. */
class FakeTokenService implements TokenService {
    @Override
    public String issue(long userId, String username) {
        return "fake:" + userId + ":" + username;
    }

    @Override
    public Optional<AuthenticatedUser> validate(String token) {
        if (token == null || !token.startsWith("fake:")) return Optional.empty();
        String[] p = token.split(":");
        return p.length == 3 ? Optional.of(new AuthenticatedUser(Long.parseLong(p[1]), p[2])) : Optional.empty();
    }
}
