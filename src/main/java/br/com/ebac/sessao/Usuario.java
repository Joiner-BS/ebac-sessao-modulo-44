package br.com.ebac.sessao;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Representa um usuário cadastrado na aplicação.
 *
 * A sessão de login será mantida separadamente,
 * no servidor, e não nesta tabela.
 */
@Entity
@Table(name = "usuarios")
public class Usuario {

    // Identificador gerado pelo banco.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nome obrigatório do usuário.
    @Column(nullable = false, length = 100)
    private String nome;

    // Email obrigatório e exclusivo, utilizado no login.
    @Column(nullable = false, unique = true, length = 254)
    private String email;

    /*
     * Armazena o hash da senha.
     * A senha original não será gravada no banco.
     */
    @Column(name = "senha_hash", nullable = false, length = 255)
    private String senhaHash;

    // Construtor sem argumentos exigido pelo JPA.
    protected Usuario() {
    }

    // Cria um cadastro com a senha já transformada em hash.
    public Usuario(String nome, String email, String senhaHash) {
        this.nome = nome;
        this.email = email;
        this.senhaHash = senhaHash;
    }

    // Retorna o identificador do cadastro.
    public Long getId() {
        return id;
    }

    // Retorna o nome do usuário.
    public String getNome() {
        return nome;
    }

    // Retorna o email utilizado no login.
    public String getEmail() {
        return email;
    }

    // Permite ao serviço verificar a senha durante o login.
    public String getSenhaHash() {
        return senhaHash;
    }
}
