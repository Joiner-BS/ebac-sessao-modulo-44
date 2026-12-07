package br.com.ebac.sessao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Disponibiliza as operações de persistência dos usuários.
 *
 * Usuario é a entidade gerenciada.
 * Long é o tipo de sua chave primária.
 */
public interface UsuarioRepository
        extends JpaRepository<Usuario, Long> {

    // Busca um usuário pelo email; retorna vazio se não existir.
    Optional<Usuario> findByEmail(String email);

    // Verifica se o email já está cadastrado.
    boolean existsByEmail(String email);
}