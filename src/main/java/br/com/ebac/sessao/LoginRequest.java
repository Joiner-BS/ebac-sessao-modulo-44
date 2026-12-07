package br.com.ebac.sessao;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Credenciais recebidas no corpo do POST /login.
 */
public record LoginRequest(

        // Identifica o usuário que deseja entrar.
        @NotBlank
        @Email
        @Size(max = 254)
        String email,

        // Será comparada com o hash armazenado no banco.
        @NotBlank
        @Size(min = 8, max = 128)
        String senha

) {
}