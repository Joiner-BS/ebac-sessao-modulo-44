package br.com.ebac.sessao;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Dados recebidos no corpo do POST /usuarios.
 *
 * A senha é recebida para gerar o hash, mas não será
 * devolvida na resposta nem armazenada em texto puro.
 */
public record CadastroRequest(

        // Exige um nome preenchido com até 100 caracteres.
        @NotBlank
        @Size(max = 100)
        String nome,

        // Exige um email preenchido e com formato válido.
        @NotBlank
        @Email
        @Size(max = 254)
        String email,

        // Define o tamanho permitido para a senha de cadastro.
        @NotBlank
        @Size(min = 8, max = 128)
        String senha

) {
}