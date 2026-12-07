package br.com.ebac.sessao;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;

/**
 * Configura o componente utilizado para gerar e verificar
 * os hashes das senhas dos usuários da API.
 */
@Configuration
public class SenhaConfig {

    /**
     * Disponibiliza um PasswordEncoder para injeção
     * nas classes que realizam cadastro e autenticação.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    }
}