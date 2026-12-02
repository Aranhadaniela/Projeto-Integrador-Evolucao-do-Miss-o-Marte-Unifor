package com.marte.server.web;

import com.marte.server.security.AuthenticatedUser;
import com.marte.server.security.TokenService;
import com.marte.server.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/** Exige "Authorization: Bearer <token>" e publica o usuario autenticado na requisicao. */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String USER_ATTRIBUTE = "authenticatedUser";
    private static final String PREFIX = "Bearer ";

    private final TokenService tokens;

    public AuthInterceptor(TokenService tokens) {
        this.tokens = tokens;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith(PREFIX)) {
            throw new UnauthorizedException("token ausente");
        }
        AuthenticatedUser user = tokens.validate(header.substring(PREFIX.length()).trim())
                .orElseThrow(() -> new UnauthorizedException("token invalido ou expirado"));
        request.setAttribute(USER_ATTRIBUTE, user);
        return true;
    }
}
