package com.marte.server.exception;


public class UsernameAlreadyExistsException extends ApiException {
    public UsernameAlreadyExistsException() {
        super(409, "nome de usuario ja esta em uso");
    }
}
