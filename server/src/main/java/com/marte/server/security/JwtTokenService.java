package com.marte.server.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.util.Base64;
import java.util.Date;
import java.util.Optional;

/** Token JWT assinado com HMAC-SHA. O segredo vem de TokenProperties (variavel de ambiente). */
@Component
public class JwtTokenService implements TokenService {

    private final SecretKey key;
    private final Duration ttl;
    private final Clock clock;

    private static final Logger LOG = LoggerFactory.getLogger(JwtTokenService.class);

    @Autowired
    public JwtTokenService(TokenProperties props, Clock clock) {
        this(segredoOuAleatorio(props.secret()), props.ttl(), clock);
    }

    /**
     * Sem MARTE_TOKEN_SECRET (desenvolvimento), gera um segredo aleatorio so para esta execucao, para o
     * servidor subir sem configuracao. O segredo nunca e registrado no log.
     */
    static String segredoOuAleatorio(String configurado) {
        if (configurado != null && !configurado.isBlank()) return configurado;
        LOG.warn("MARTE_TOKEN_SECRET nao definido: usando um segredo aleatorio desta execucao "
                + "(logins deixam de valer ao reiniciar). Defina a variavel em producao.");
        byte[] bytes = new byte[48];
        new SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }

    public JwtTokenService(String secret, Duration ttl, Clock clock) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "MARTE_TOKEN_SECRET ausente ou curto demais (minimo 32 caracteres)");
        }
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.ttl = ttl;
        this.clock = clock;
    }

    @Override
    public String issue(long userId, String username) {
        Date now = Date.from(clock.instant());
        return Jwts.builder()
                .subject(Long.toString(userId))
                .claim("username", username)
                .issuedAt(now)
                .expiration(Date.from(clock.instant().plus(ttl)))
                .signWith(key)
                .compact();
    }

    @Override
    public Optional<AuthenticatedUser> validate(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        try {
            Claims c = Jwts.parser().verifyWith(key).clock(() -> Date.from(clock.instant()))
                    .build().parseSignedClaims(token).getPayload();
            return Optional.of(new AuthenticatedUser(Long.parseLong(c.getSubject()), c.get("username", String.class)));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
