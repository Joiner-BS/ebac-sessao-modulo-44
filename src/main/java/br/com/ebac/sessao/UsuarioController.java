package br.com.ebac.sessao;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

/**
 * Disponibiliza as rotas de cadastro, login e acesso protegido.
 */
@RestController
public class UsuarioController {

    // Nomes dos atributos armazenados na sessão do servidor.
    private static final String USUARIO_ID = "usuarioId";
    private static final String EXPIRA_EM = "expiraEm";

    // Duração máxima do acesso após cada login bem-sucedido.
    private static final int DURACAO_SESSAO_SEGUNDOS = 60;

    private final UsuarioService usuarioService;

    // O Spring fornece o serviço ao criar o controller.
    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    /**
     * Cadastra o usuário no banco.
     * O cadastro não realiza login automaticamente.
     */
    @PostMapping("/usuarios")
    public ResponseEntity<UsuarioResponse> cadastrar(
            @RequestBody @Valid CadastroRequest dados) {

        UsuarioResponse usuario = usuarioService.cadastrar(dados);

        // Retorna os dados públicos do usuário com HTTP 201.
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(usuario);
    }

    /**
     * Confere as credenciais e cria uma sessão de acesso temporário.
     */
    @PostMapping("/login")
    public ResponseEntity<String> login(
            @RequestBody @Valid LoginRequest dados,
            HttpServletRequest requisicao) {

        // Se as credenciais forem inválidas, o serviço retorna HTTP 401.
        Usuario usuario = usuarioService.autenticar(dados);

        // Após autenticar, encerra uma eventual sessão anterior.
        HttpSession sessaoAnterior = requisicao.getSession(false);

        if (sessaoAnterior != null) {
            sessaoAnterior.invalidate();
        }

        // Cria uma nova sessão, com um novo identificador.
        HttpSession sessao = requisicao.getSession(true);

        // Limita também o período de inatividade da sessão.
        sessao.setMaxInactiveInterval(DURACAO_SESSAO_SEGUNDOS);

        // Guarda somente a identificação do usuário e o prazo de acesso.
        sessao.setAttribute(USUARIO_ID, usuario.getId());
        sessao.setAttribute(
                EXPIRA_EM,
                Instant.now().plusSeconds(DURACAO_SESSAO_SEGUNDOS)
        );

        return ResponseEntity.ok(
                "Login realizado. Acesso válido por 1 minuto."
        );
    }

    /**
     * Permite o acesso somente enquanto a sessão estiver válida.
     */
    @GetMapping("/acesso")
    public ResponseEntity<String> acessar(
            HttpServletRequest requisicao) {

        // Procura a sessão existente sem criar outra.
        HttpSession sessao = requisicao.getSession(false);

        if (sessao == null) {
            return acessoNegado();
        }

        // Recupera os atributos definidos no login.
        Object usuarioId = sessao.getAttribute(USUARIO_ID);
        Object prazo = sessao.getAttribute(EXPIRA_EM);

        // Uma sessão sem os atributos esperados não concede acesso.
        if (!(usuarioId instanceof Long)
                || !(prazo instanceof Instant)) {

            sessao.invalidate();
            return acessoNegado();
        }

        Instant expiraEm = (Instant) prazo;

        // Bloqueia no instante da expiração ou depois dele.
        // Consultar esta rota não altera o prazo armazenado.
        if (!Instant.now().isBefore(expiraEm)) {
            sessao.invalidate();
            return acessoNegado();
        }

        return ResponseEntity.ok("Acesso garantido.");
    }

    /**
     * Centraliza a resposta para ausência ou expiração da sessão.
     */
    private ResponseEntity<String> acessoNegado() {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body("Usuário não está logado.");
    }
}