# Troca em Rede

Plataforma de Troca de Produtos Online desenvolvida para a AV4 de Linguagem de Programação III na UNEB. O projeto inclui página inicial, categorias, cadastro e gestão de contas com login.

## Estrutura

- `frontend/src/app/inicio` contém a página inicial.
- `frontend/src/app/categorias` contém o modelo e o serviço HTTP de categorias.
- `frontend/src/app/usuarios` contém a listagem e o formulário de contas.
- `frontend/src/app/sessao` contém a tela de login, o serviço de sessão e o guard.
- `frontend/src/app/shared` contém componentes usados em mais de uma página.
- `backend/src/main/java/br/uneb/lp3/trocaemrede` organiza a API em `controller`, `service`, `repository`, `model` e `dto`.

## Executar localmente

Use Java 25 e Node.js 24. O projeto usa Spring Boot 4.0.10, Angular 21.2.27, Angular Material 21.2.14 e H2 em memória. O Maven Wrapper instala a versão do Maven usada pelo projeto. Configure `JAVA_HOME` para o JDK 25 se houver mais de uma versão do Java instalada.

Em um terminal, a partir da raiz do repositório, suba o backend.

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

No macOS ou Linux, use `./mvnw spring-boot:run`.

Em outro terminal, também a partir da raiz, suba o frontend.

```powershell
cd frontend
npm ci
npm start
```

Abra [http://localhost:4200](http://localhost:4200). Durante o desenvolvimento, o Angular encaminha `/api` para o backend na porta `8080`.

## Login e sessão

Clique em **Entrar** na página inicial. As contas fictícias `amanda@example.com` e `bruno@example.com` usam a senha `lp3-demo-2026`. Também é possível criar uma conta na tela de login.

| Método e rota | Resultado |
| --- | --- |
| `GET /api/sessao` | Retorna `200` com ID, nome e e-mail da conta conectada, ou `204` sem login. |
| `POST /api/sessao` | Recebe `email` e `senha` em formulário URL-encoded. Retorna `204` no sucesso ou `401` com credenciais inválidas. |
| `DELETE /api/sessao` | Encerra a sessão e retorna `204`. |

O Spring Security compara a senha com o hash gravado no H2 e mantém a sessão no servidor. O navegador envia o cookie `JSESSIONID` nas próximas chamadas. Para testar por um cliente HTTP, consulte a sessão antes da primeira escrita e após o login, mantenha os cookies e envie o valor de `XSRF-TOKEN` no cabeçalho `X-XSRF-TOKEN` nas requisições que alteram dados. O Angular faz isso automaticamente.

## API de usuários

A aplicação carrega cinco usuários fictícios na inicialização. O cadastro é público. A lista exige login, e cada conta só pode editar ou excluir o próprio cadastro.

| Método e rota | Resultado |
| --- | --- |
| `GET /api/usuarios` | Lista usuários em ordem alfabética. |
| `GET /api/usuarios/{id}` | Consulta um usuário. |
| `POST /api/usuarios` | Cria um usuário e retorna `201` com a URL do novo registro em `Location`. |
| `PUT /api/usuarios/{id}` | Atualiza um usuário existente. |
| `DELETE /api/usuarios/{id}` | Exclui um usuário e retorna `204`. |

Corpo JSON para cadastro em `POST /api/usuarios`.

```json
{
  "dados": {
    "nome": "Rita Porto",
    "email": "rita@example.com",
    "cidade": "Salvador",
    "telefone": "(71) 90000-0000"
  },
  "senha": "demo-rita-2026"
}
```

Para atualizar, envie apenas o objeto `dados` como corpo da requisição, conforme o exemplo.

```json
{
  "nome": "Rita Porto",
  "email": "rita@example.com",
  "cidade": "Salvador",
  "telefone": "(71) 90000-0000"
}
```

O formulário Angular faz a validação inicial e chama o `UsuarioService` do frontend. O `UsuarioController` valida o DTO de entrada e delega ao `UsuarioService` do backend, que usa o `UsuarioRepository` para gravar ou consultar a entidade `Usuario` via JPA.

A API retorna `400` com os erros de validação, `404` para usuário inexistente e `409` para e-mail em uso. O banco gera o ID e garante a unicidade do e-mail armazenado em minúsculas.

## API de categorias

`GET /api/categorias` retorna `200 OK` e a lista de categorias em ordem alfabética. Na inicialização, `data.sql` carrega Casa e jardim, Eletrônicos, Esporte e lazer, Livros e Moda e acessórios. Como o H2 é em memória, os dados são recriados quando o backend reinicia.

```powershell
Invoke-RestMethod http://localhost:8080/api/categorias
```

Exemplo de um objeto da lista retornada.

```json
{
  "id": 1,
  "codigo": "CASA_E_JARDIM",
  "nome": "Casa e jardim",
  "descricao": "Utensílios, decoração e itens de jardim."
}
```

## Verificar

- No `backend`, execute `.\mvnw.cmd verify` no Windows ou `./mvnw verify` no macOS e Linux. O teste de integração verifica o endpoint com os dados carregados no H2.
- No `frontend`, execute `npm run build` para compilar a aplicação.

## Imagem da página inicial

A foto de abertura foi criada com a ferramenta ImageGen e está em `frontend/public/imagens/objetos-para-troca.webp`.

> Photorealistic editorial landing page photo for a Brazilian community barter marketplace. A lightly used olive green canvas backpack, a small vintage black analog camera, a short stack of paperback books, and a pair of warm off-white headphones arranged naturally on a light oak tabletop against a sunlit muted olive-green plaster wall. Natural side lighting and soft shadows, quiet warm organic textures, refined art direction, landscape 3:2, leave enough margin around objects for a small crop, full-bleed photo, no people, no legible text or logos, no watermarks.
