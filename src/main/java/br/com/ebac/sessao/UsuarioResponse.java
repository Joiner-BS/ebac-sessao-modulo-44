package br.com.ebac.sessao;

/**
 * Dados públicos devolvidos após o cadastro.
 *
 * Não inclui a senha nem seu hash.
 */
public record UsuarioResponse(
        Long id,
        String nome,
        String email
) {
}