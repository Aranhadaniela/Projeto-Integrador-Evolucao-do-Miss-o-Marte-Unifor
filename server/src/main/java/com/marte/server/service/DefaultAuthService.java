package com.marte.server.service;

import com.marte.server.domain.User;
import com.marte.server.repository.UserRepository;
import com.marte.server.security.PasswordHasher;
import com.marte.server.security.TokenService;
import com.marte.server.web.dto.AuthResponse;
import com.marte.server.web.dto.LoginRequest;
import com.marte.server.web.dto.RegisterRequest;
import com.marte.server.web.error.UnauthorizedException;
import com.marte.server.web.error.UsernameAlreadyExistsException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.Clock;

@Service
public class DefaultAuthService implements AuthService {

    private static final String INVALID_CREDENTIALS = "usuario ou senha invalidos";

    private final UserRepository users;
    private final PasswordHasher hasher;
    private final TokenService tokens;
    private final Clock clock;

    public DefaultAuthService(UserRepository users, PasswordHasher hasher, TokenService tokens, Clock clock) {
        this.users = users;
        this.hasher = hasher;
        this.tokens = tokens;
        this.clock = clock;
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (users.existsByUsername(request.username())) {
            throw new UsernameAlreadyExistsException();
        }
        User user;
        try {
            user = users.saveAndFlush(new User(request.username(), hasher.hash(request.password()), clock.instant()));
        } catch (DataIntegrityViolationException e) { // corrida entre duas requisicoes
            throw new UsernameAlreadyExistsException();
        }
        return new AuthResponse(tokens.issue(user.getId(), user.getUsername()), user.getUsername());
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        User user = users.findByUsername(request.username())
                .filter(u -> hasher.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new UnauthorizedException(INVALID_CREDENTIALS));
        return new AuthResponse(tokens.issue(user.getId(), user.getUsername()), user.getUsername());
    }
}
