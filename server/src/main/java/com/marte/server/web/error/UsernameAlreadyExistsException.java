package com.marte.server.web.error;

import org.springframework.http.HttpStatus;

public class UsernameAlreadyExistsException extends ApiException {
    public UsernameAlreadyExistsException() {
        super(HttpStatus.CONFLICT, "nome de usuario ja esta em uso");
    }
}
