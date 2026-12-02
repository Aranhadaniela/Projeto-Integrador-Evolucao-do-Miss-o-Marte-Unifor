package com.marte.server.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "nome de usuario e obrigatorio")
        @Size(min = 3, max = 20, message = "nome de usuario deve ter de 3 a 20 caracteres")
        @Pattern(regexp = "^[A-Za-z0-9_]*$", message = "nome de usuario aceita apenas letras, numeros e _")
        String username,

        @NotBlank(message = "senha e obrigatoria")
        @Size(min = 8, max = 72, message = "senha deve ter de 8 a 72 caracteres")
        String password) {
}
