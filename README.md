# Troca em Rede

Plataforma de Troca de Produtos Online desenvolvida para a AV4 de Linguagem de Programação III na UNEB. A primeira etapa entrega a página inicial e a lista de categorias consultada no banco.

## Estrutura

- `frontend/src/app/inicio` contém a página inicial.
- `frontend/src/app/categorias` contém o modelo e o serviço HTTP de categorias.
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

## API de usuários

A aplicação carrega cinco usuários fictícios na inicialização. No menu **Usuários**, é possível listar, cadastrar, editar e excluir esses registros. A autenticação pertence à próxima etapa.

| Método e rota | Resultado |
| --- | --- |
| `GET /api/usuarios` | Lista usuários em ordem alfabética. |
| `GET /api/usuarios/{id}` | Consulta um usuário. |
| `POST /api/usuarios` | Cria um usuário e retorna `201` com a URL do novo registro em `Location`. |
| `PUT /api/usuarios/{id}` | Atualiza um usuário existente. |
| `DELETE /api/usuarios/{id}` | Exclui um usuário e retorna `204`. |

Corpo JSON para cadastrar ou atualizar.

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
