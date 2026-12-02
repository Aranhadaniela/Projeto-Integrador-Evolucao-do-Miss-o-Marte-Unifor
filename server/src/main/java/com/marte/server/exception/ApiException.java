package com.marte.server.exception;

/**
 * Erro de caso de uso com um codigo de resultado (equivalente a status HTTP). Nao depende de
 * Spring/web: o GlobalExceptionHandler traduz o codigo para a resposta.
 */
public class ApiException extends RuntimeException {
    private final int status;

    public ApiException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int status() {
        return status;
    }
}
