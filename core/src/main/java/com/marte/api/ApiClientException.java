package com.marte.api;

/** Falha numa chamada a API. status 0 = erro de rede/timeout. */
public class ApiClientException extends RuntimeException {
    private final int status;

    public ApiClientException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int status() {
        return status;
    }
}
