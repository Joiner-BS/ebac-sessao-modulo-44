# API de usuários com sessão — Módulo 44 EBAC

Aplicação de estudo desenvolvida com Spring Boot para cadastrar usuários
no PostgreSQL e controlar o acesso a uma rota por meio de sessão.

## Tecnologias

- Java 25
- Spring Boot
- Maven
- Spring Web
- Spring Data JPA
- PostgreSQL
- Jakarta Validation
- Spring Security Crypto para hash de senhas com PBKDF2

## Funcionamento

O cadastro salva o usuário no banco, sem realizar login automaticamente.

Após um login válido, a aplicação cria uma sessão no servidor.
O cliente recebe um cookie JSESSIONID, que identifica essa sessão.

O acesso protegido permanece autorizado por 60 segundos desde o login.
Consultar a rota não renova esse prazo.

Após a expiração, é necessário realizar outro login.

As sessões ficam em memória e são perdidas quando a aplicação é reiniciada.
Os usuários permanecem armazenados no PostgreSQL.

## Configuração

É necessário ter Java 25 e PostgreSQL disponíveis.

Prepare um banco chamado `ebac_modulo44`, cujo proprietário seja
o usuário `ebac_modulo44_app`, com permissão de login.

A aplicação utiliza as seguintes configurações:

- PostgreSQL: localhost:5432
- Banco: ebac_modulo44
- Usuário: ebac_modulo44_app
- Porta HTTP: 8084

Defina a variável de ambiente `EBAC_MODULO44_DB_PASSWORD`
com a senha atribuída a esse usuário do PostgreSQL.

A senha real não deve ser incluída no código ou no repositório.

A configuração `spring.jpa.hibernate.ddl-auto=update` permite que
o Hibernate crie ou atualize as tabelas utilizadas neste exercício.

## Execução pelo IntelliJ

1. Abra o projeto e sincronize o Maven.
2. Selecione o JDK 25.
3. Crie uma configuração de execução para a classe
   `br.com.ebac.sessao.EbacSessaoModulo44Application`.
4. Adicione a variável de ambiente `EBAC_MODULO44_DB_PASSWORD`.
5. Execute a aplicação.

## Execução pelo terminal

Com a variável de ambiente configurada no terminal:

No Git Bash ou Linux/macOS:

```bash
./mvnw spring-boot:run
```

No PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

## Endpoints

| Método | Rota | Função |
|---|---|---|
| POST | /usuarios | Cadastrar usuário |
| POST | /login | Autenticar e criar sessão |
| GET | /acesso | Consultar rota protegida |

### Cadastrar usuário

POST http://localhost:8084/usuarios

Body → raw → JSON:

```json
{
  "nome": "Usuario Teste",
  "email": "teste@example.com",
  "senha": "Estudo44!Teste"
}
```

Retorna `201 Created`, com id, nome e e-mail.
A resposta não inclui a senha nem seu hash.

Um e-mail já cadastrado retorna `409 Conflict`.

### Realizar login

POST http://localhost:8084/login

Body → raw → JSON:

```json
{
  "email": "teste@example.com",
  "senha": "Estudo44!Teste"
}
```

Retorna `200 OK`:

```text
Login realizado. Acesso válido por 1 minuto.
```

Credenciais inválidas retornam `401 Unauthorized`.

### Consultar acesso protegido

GET http://localhost:8084/acesso

O cliente deve enviar o cookie JSESSIONID recebido no login.
No Postman, mantenha o gerenciamento de cookies habilitado e utilize
localhost tanto no login quanto na consulta.

Dentro do prazo, retorna `200 OK`:

```text
Acesso garantido.
```

Sem sessão autenticada ou após a expiração, retorna `401 Unauthorized`:

```text
Usuário não está logado.
```

## Validações de entrada

- Nome obrigatório, com até 100 caracteres.
- E-mail obrigatório, em formato válido e com até 254 caracteres.
- Senha obrigatória, com 8 a 128 caracteres.
- Dados que violam essas restrições retornam `400 Bad Request`.
- O e-mail é normalizado antes do cadastro e da autenticação.

## Verificações manuais realizadas

- Acesso sem login retorna 401.
- Cadastro retorna 201 e persiste o usuário no PostgreSQL.
- Senha armazenada como hash.
- E-mail duplicado retorna 409.
- Senha incorreta retorna 401.
- Login válido permite acesso à rota protegida.
- Acesso expira após 60 segundos.
- Consultas intermediárias não renovam o prazo.
- Novo login permite novo período de acesso.

## Escopo

Exercício didático de autenticação stateful com sessão.
Não utiliza JWT ou OAuth2.