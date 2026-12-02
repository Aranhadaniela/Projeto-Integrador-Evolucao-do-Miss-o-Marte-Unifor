package com.marte.server.security;

import java.util.Optional;

/** Contrato: issue() gera um token; validate() devolve o id do usuario ou vazio se invalido/expirado. */
public interface TokenService {
    String issue(long userId, String username);
    Optional<AuthenticatedUser> validate(String token);
}
