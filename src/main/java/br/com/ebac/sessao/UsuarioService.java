package br.com.ebac.sessao;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

/**
 * Reúne as regras de cadastro e autenticação dos usuários.
 */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * O Spring fornece o repositório e o componente
     * de criptografia configurado em SenhaConfig.
     */
    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Cadastra um usuário e retorna somente seus dados públicos.
     */
    public UsuarioResponse cadastrar(CadastroRequest dados) {

        // Padroniza o e-mail antes de consultar e salvar.
        String email = normalizarEmail(dados.email());

        // Impede o cadastro de outro usuário com o mesmo e-mail.
        if (usuarioRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "E-mail já cadastrado."
            );
        }

        // Gera o hash: a senha original não será salva no banco.
        String senhaHash = passwordEncoder.encode(dados.senha());

        Usuario usuario = new Usuario(
                dados.nome().strip(),
                email,
                senhaHash
        );

        // Persiste o usuário e recebe seu identificador gerado.
        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        // A resposta não contém a senha nem seu hash.
        return new UsuarioResponse(
                usuarioSalvo.getId(),
                usuarioSalvo.getNome(),
                usuarioSalvo.getEmail()
        );
    }

    /**
     * Confere as credenciais e retorna o usuário autenticado.
     * A criação da sessão será realizada pelo controller.
     */
    public Usuario autenticar(LoginRequest dados) {

        String email = normalizarEmail(dados.email());

        // Retorna HTTP 401 se o e-mail não estiver cadastrado.
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "E-mail ou senha inválidos."
                ));

        // Compara a senha recebida com o hash armazenado.
        boolean senhaCorreta = passwordEncoder.matches(
                dados.senha(),
                usuario.getSenhaHash()
        );

        // Usa a mesma mensagem para ambas as credenciais inválidas.
        if (!senhaCorreta) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "E-mail ou senha inválidos."
            );
        }

        return usuario;
    }

    /**
     * Remove espaços nas extremidades e converte o e-mail
     * para letras minúsculas, independentemente do idioma do sistema.
     */
    private String normalizarEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}