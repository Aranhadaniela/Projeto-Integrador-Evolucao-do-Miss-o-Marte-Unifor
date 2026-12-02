package com.marte.server.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "nome de usuario e obrigatorio") @Size(max = 20, message = "nome de usuario invalido") String username,
        @NotBlank(message = "senha e obrigatoria") @Size(max = 72, message = "senha invalida") String password) {
}
