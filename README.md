# Troca em Rede 🌐

Plataforma de Troca de Produtos Online desenvolvida para a AV4 de Linguagem de Programação III na UNEB. O projeto inclui cadastro de contas, login, gestão de anúncios, catálogo público com busca e filtros, propostas de troca com mensagens, lista de desejos e avaliação após a conclusão da troca.

## Integrantes

- Rafael Rodrigues
- Gustavo Henrique
- Marcelo Liryo
- Janderson Blanski

## Estrutura

- `frontend/src/app/inicio` contém a página inicial.
- `frontend/src/app/categorias` contém o modelo e o serviço HTTP de categorias.
- `frontend/src/app/usuarios` contém a listagem e o formulário de contas.
- `frontend/src/app/itens` contém a listagem e o formulário de anúncios.
- `frontend/src/app/catalogo` contém a busca pública de anúncios e seus filtros.
- `frontend/src/app/desejos` contém a lista de desejos (favoritos).
- `frontend/src/app/propostas` contém o formulário de envio, o histórico e o diálogo de mensagens das propostas.
- `frontend/src/app/avaliacoes` contém os diálogos e o serviço de avaliação e reputação.
- `frontend/src/app/sessao` contém a tela de login, o serviço de sessão e o guard.
- `frontend/src/app/shared` contém componentes usados em mais de uma página.
- `backend/src/main/java/br/uneb/lp3/trocaemrede` organiza a API em `controller`, `service`, `repository`, `model`, `dto`, `exception`, `security` e `config`.
- `docs/api-troca-em-rede.http` contém a coleção de requisições HTTP cobrindo todos os endpoints da API.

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

Clique em **Entrar** na página inicial. No perfil local `demo` (padrão), as contas fictícias `amanda@example.com` e `bruno@example.com` usam a senha `lp3demo`. A carga dessas contas só roda quando esse perfil está ativo. Também é possível criar uma conta na tela de login.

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
| `GET /api/usuarios` | Lista ID, nome e cidade em ordem alfabética. Os contatos ficam na consulta individual do titular. |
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

## API de anúncios

Entre como Amanda ou Bruno e abra **Meus anúncios**. Cada uma dessas contas começa com dois anúncios disponíveis e pode cadastrar outros.

| Método e rota | Resultado |
| --- | --- |
| `GET /api/itens` | Lista os anúncios da conta conectada. |
| `GET /api/itens/{id}` | Consulta um anúncio da conta conectada. |
| `POST /api/itens` | Cria um anúncio disponível e retorna `201`. |
| `PUT /api/itens/{id}` | Edita um anúncio disponível do próprio usuário. |
| `DELETE /api/itens/{id}` | Exclui um anúncio disponível e retorna `204`. |

Exemplo de JSON para cadastrar ou editar. Consulte `GET /api/categorias` para obter o ID da categoria. A foto é opcional. Use uma URL HTTP ou HTTPS ou o caminho de uma foto local, como `/imagens/anuncios/camera.jpg`.

```json
{
  "titulo": "Teclado",
  "descricao": "Acompanha caixa e manual.",
  "categoriaId": 2,
  "estadoConservacao": "BOM",
  "fotoUrl": null
}
```

O Spring usa a sessão para identificar o dono do anúncio. A API retorna `403` em tentativas de acessar anúncios alheios e `409` ao tentar editar ou excluir um anúncio reservado ou trocado. Os estados de conservação disponíveis são `NOVO`, `COMO_NOVO`, `BOM` e `REGULAR`.

## API do catálogo

Abra **Catálogo** no menu ou escolha uma categoria na página inicial. Os filtros também ficam na URL da página para manter a busca ao recarregar ou compartilhar o link.

`GET /api/catalogo` é público e devolve apenas anúncios disponíveis, ordenados do mais recente para o mais antigo. Os filtros podem ser combinados.

| Parâmetro | Comportamento |
| --- | --- |
| `busca` | Busca trecho do título ou da descrição, sem diferenciar maiúsculas de minúsculas. |
| `categoriaId` | Restringe à categoria informada. |
| `estadoConservacao` | Restringe a `NOVO`, `COMO_NOVO`, `BOM` ou `REGULAR`. |
| `pagina` | Número da página, começando em `0`. |
| `tamanho` | Anúncios por página. O padrão é seis e o máximo é 30. |

```powershell
Invoke-RestMethod 'http://localhost:8080/api/catalogo?busca=fone&estadoConservacao=BOM&pagina=0'
```

A resposta contém `itens`, `pagina`, `totalElementos`, `totalPaginas` e `itensPropriosIds`. O último campo indica quais itens da página pertencem à conta conectada e vem vazio sem login. A consulta aplica os filtros e a paginação no banco.

## API de propostas

Para testar pela interface, entre como Amanda, abra o **Catálogo** e escolha **Propor troca** na Mochila de lona de Bruno. É possível oferecer a Câmera analógica e a Coleção de romances na mesma proposta. A mensagem é opcional.

| Método e rota | Resultado |
| --- | --- |
| `GET /api/catalogo/{id}` | Carrega o anúncio desejado no formulário. Exige login, item disponível e dono diferente da conta conectada. |
| `POST /api/propostas` | Valida os itens e cria uma proposta pendente, retornando `201` com a proposta e seu status. |
| `GET /api/propostas` | Retorna as propostas `enviadas` e `recebidas` pela conta conectada, da mais recente à mais antiga. |
| `POST /api/propostas/{id}/aceite` | O dono do item desejado aceita, reserva os itens e recusa as propostas pendentes que usam algum deles. |
| `POST /api/propostas/{id}/recusa` | O dono do item desejado recusa a proposta pendente. |
| `POST /api/propostas/{id}/cancelamento` | Quem enviou a proposta pode cancelá-la enquanto estiver pendente. |
| `POST /api/propostas/{id}/conclusao` | Um dos participantes confirma que a troca aceita aconteceu. Retorna `204`. |

Exemplo de corpo JSON para enviar a proposta. Consulte o catálogo para obter o ID desejado e `GET /api/itens` para ver os IDs dos anúncios da conta conectada.

```json
{
  "itemDesejadoId": 4,
  "itensOfertadosIds": [1, 2],
  "mensagem": "Você tem interesse nesses dois itens?"
}
```

O Spring identifica o proponente pela sessão. O service exige pelo menos um item próprio disponível na oferta e verifica se o item desejado está disponível e pertence a outra pessoa. O envio salva os vínculos no H2 e mantém os anúncios disponíveis.

Depois do envio, use **Ver minhas propostas** ou o menu **Propostas**. A proposta aparece em **Enviadas** para Amanda. Na conta do Bruno, ela aparece em **Recebidas**. As duas abas mostram os anúncios, a outra pessoa, a data, o status e a mensagem, quando houver. O histórico consulta os vínculos gravados no banco.

### Da tela ao banco no aceite

O histórico conserva os títulos dos anúncios no momento do envio. Se alguém editar o conteúdo de um anúncio, as propostas pendentes que o envolvem passam a **Desatualizada**. Para trocar nas novas condições, é preciso enviar outra proposta pelo catálogo.

Em **Propostas → Recebidas**, Bruno escolhe **Aceitar** e confirma. O Angular envia o ID da proposta na URL. O `PropostaController` identifica Bruno pela sessão e chama `PropostaService.aceitar`. As três ações retornam `204` no sucesso, `403` para a pessoa sem permissão e `409` se a proposta já saiu de pendente.

O serviço abre uma transação e bloqueia a linha de controle no H2 antes de ler a proposta. Confere quem recebeu a oferta, se ela está pendente e se todos os itens estão disponíveis. O JPA grava a proposta como aceita, os itens como reservados e as propostas pendentes concorrentes como recusadas. Se alguma gravação falhar, o banco desfaz todas. O Angular consulta o histórico novamente para exibir os estados gravados.

Se outra requisição tentar aceitar uma proposta pela mesma mochila, ela aguarda a liberação da trava. Ao prosseguir, encontra sua proposta recusada e recebe `409`. O envio de propostas, a recusa, o cancelamento e a edição ou exclusão de anúncios usam a mesma trava. As consultas ao catálogo e ao histórico continuam livres.

### Da tela ao banco na conclusão

Para concluir uma troca, abra a proposta **Aceita** em **Enviadas** ou **Recebidas** e confirme **Concluir troca** após a entrega. O Angular envia o ID, o controller identifica a conta pela sessão e o serviço verifica a participação, o aceite e a reserva de todos os itens. Na mesma transação do H2, a proposta passa a `CONCLUIDA` e o item desejado e todos os ofertados passam a `TROCADO`. As duas contas veem o resultado no histórico. Uma segunda tentativa recebe `409`.

## API de avaliações (RF08)

Após a conclusão de uma troca (`CONCLUIDA`), cada participante pode avaliar o outro uma única vez com nota de 1 a 5 e comentário opcional. O backend identifica automaticamente avaliador e avaliado a partir da sessão e da proposta.

| Método e rota | Resultado |
| --- | --- |
| `POST /api/propostas/{id}/avaliacoes` | Registra avaliação após a troca concluída (`201`). Retorna `403` para terceiros e `409` se a proposta não estiver concluída ou se já tiver sido avaliada pela conta. |
| `GET /api/propostas/{id}/avaliacoes` | Lista as avaliações registradas para a proposta (apenas participantes). |
| `GET /api/usuarios/{id}/avaliacoes` | Retorna a média de notas, total e lista de avaliações recebidas por um usuário. |

Exemplo de corpo JSON para `POST /api/propostas/{id}/avaliacoes`:

```json
{
  "nota": 5,
  "comentario": "Troca rápida e item em excelente estado."
}
```

## API de lista de desejos (RF09)

Usuários autenticados podem salvar anúncios de outras pessoas nos favoritos pelo **Catálogo** e gerenciá-los na tela **Favoritos** (`/desejos`).

| Método e rota | Resultado |
| --- | --- |
| `GET /api/desejos` | Lista os anúncios salvos na lista de desejos da conta conectada. |
| `POST /api/desejos/{itemId}` | Adiciona um anúncio de outro usuário aos favoritos (`201`). Retorna `409` para anúncio próprio ou duplicado e `404` se inexistente. |
| `DELETE /api/desejos/{itemId}` | Remove o anúncio da lista de desejos (`204`). |

## API de mensagens da proposta (RF10)

Os dois participantes de uma proposta podem trocar mensagens vinculadas a ela enquanto a negociação estiver ativa (`PENDENTE` ou `ACEITA`). Depois que a proposta é encerrada, o histórico continua legível e novos envios retornam `409`.

| Método e rota | Resultado |
| --- | --- |
| `GET /api/propostas/{id}/mensagens` | Lista as mensagens da proposta em ordem cronológica (apenas participantes). |
| `POST /api/propostas/{id}/mensagens` | Envia uma mensagem vinculada à proposta (`201`). Retorna `400` se vazia, `403` para terceiros e `409` se a proposta estiver encerrada. |

Exemplo de corpo JSON para `POST /api/propostas/{id}/mensagens`:

```json
{
  "conteudo": "Podemos combinar a entrega na UNEB amanhã às 14h?"
}
```

## Demonstração no H2

O perfil `demo` cria cinco categorias, cinco usuários, 15 anúncios, cinco propostas e cinco avaliações. Três trocas concluídas usam seis itens trocados. Uma proposta aceita mantém dois itens reservados. A proposta pendente de Elisa para Camila envolve dois dos sete anúncios disponíveis. Os cinco anúncios originais ficam livres para uma troca nova. As avaliações aparecem na reputação dos usuários.

1. Inicie o backend e abra [o console H2](http://127.0.0.1:8080/h2-console/). Use o driver `org.h2.Driver`, a URL JDBC `jdbc:h2:mem:trocaemrede;IFEXISTS=TRUE`, o usuário `sa` e a senha em branco. A opção `IFEXISTS` evita criar outro banco por engano. O console aceita conexões locais no perfil de demonstração.
2. Abra o Angular em uma janela normal e em uma janela privativa. Entre como Amanda na primeira e Bruno na segunda. Amanda oferece a câmera e os romances pela mochila de Bruno.
3. Execute a consulta abaixo no console após o envio, após Bruno aceitar em **Propostas → Recebidas** e após um participante concluir a troca. Ela mostra uma linha por item ofertado na proposta mais recente.

```sql
SELECT p.id, p.status AS proposta, d.titulo AS desejado, d.status AS situacao_desejado,
       o.titulo AS oferta, o.status AS situacao_oferta
FROM propostas p
JOIN itens d ON d.id = p.item_desejado_id
JOIN proposta_itens_ofertados po ON po.proposta_id = p.id
JOIN itens o ON o.id = po.item_id
WHERE p.id = (SELECT MAX(id) FROM propostas)
ORDER BY o.id;
```

| Ação | Proposta | Mochila, câmera e romances |
| --- | --- | --- |
| Enviar | PENDENTE | DISPONIVEL |
| Aceitar | ACEITA | RESERVADO |
| Concluir | CONCLUIDA | TROCADO |

Reinicie o backend entre o roteiro da interface e a execução completa da coleção HTTP. Ambos usam os mesmos anúncios e a reinicialização recria a carga do H2 em memória.

As fotos dos anúncios estão em `frontend/public/imagens/anuncios`. O Angular as serve localmente, inclusive durante a edição. As imagens vieram do [Unsplash](https://unsplash.com/license).

<details>
<summary>Originais das 15 fotografias</summary>

[camera.jpg](https://images.unsplash.com/photo-1510127034890-ba27508e9f1c) · [romances.jpg](https://images.unsplash.com/photo-1495446815901-a7297e633e8d) · [fones.jpg](https://images.unsplash.com/photo-1505740420928-5e560c06d30e) · [mochila.jpg](https://images.unsplash.com/photo-1553062407-98eeb64c6a62) · [fotografia.jpg](https://images.unsplash.com/photo-1543002588-bfa74002ed7e) · [relogio.jpg](https://images.unsplash.com/photo-1524805444758-089113d48a6d) · [teclado.jpg](https://images.unsplash.com/photo-1587829741301-dc798b83add3) · [tenis.jpg](https://images.unsplash.com/photo-1542291026-7eec264c27ff) · [oculos.jpg](https://images.unsplash.com/photo-1511499767150-a48a237f0083) · [planta.jpg](https://images.unsplash.com/photo-1485955900006-10f4d324d411) · [caneca.jpg](https://images.unsplash.com/photo-1514228742587-6b1558fcca3d) · [bicicleta.jpg](https://images.unsplash.com/photo-1485965120184-e220f721d03e) · [vinil.jpg](https://images.unsplash.com/photo-1603048588665-791ca8aea617) · [bola.jpg](https://images.unsplash.com/photo-1579952363873-27f3bade9f55) · [poesia.jpg](https://images.unsplash.com/photo-1544947950-fa07a98d237f)

</details>

## Coleção de requisições

Abra [docs/api-troca-em-rede.http](docs/api-troca-em-rede.http) no REST Client do VS Code e execute as 47 requisições em ordem com **Send Request**. O arquivo aponta para o Spring em `127.0.0.1:8080`. Mantenha `rest-client.rememberCookiesForSubsequentRequests` ativo. O cliente guarda `JSESSIONID` e `XSRF-TOKEN`. Cada consulta de sessão fornece em `X-XSRF-TOKEN` o valor puro do cookie para as próximas escritas. Os pedidos nomeados recuperam os IDs criados e renovam o token após cada login.

Para uma demonstração curta, parta de uma sessão anônima e execute os passos **11 a 13** para entrar como Amanda. Mostre o código HTTP e o campo `detail` das respostas seguintes.

| Passo | Caso | Resposta esperada |
| --- | --- | --- |
| 14 | ID negativo | 400 · O ID deve ser positivo. |
| 15 | Título vazio | 400 · Revise os campos informados. O campo `erros.titulo` indica o ajuste. |
| 16 | Conversa de Elisa e Camila | 403 · Somente os participantes podem acessar as mensagens desta proposta. |
| 17 | Anúncio inexistente | 404 · Anúncio não encontrado. |
| 18 | Proposta pelo próprio anúncio | 409 · Escolha um anúncio de outra pessoa para propor a troca. |

## Verificar

- No `backend`, execute `.\mvnw.cmd verify` no Windows ou `./mvnw verify` no macOS e Linux. O teste de integração verifica o endpoint com os dados carregados no H2.
- No `frontend`, execute `npm run build` para compilar a aplicação.
