# 🩸 HEMOVIA — Rota Vital

## Descrição do projeto

O **HEMOVIA (Rota Vital)** é um sistema para simulação da gestão e distribuição de hemocomponentes em uma rede de hemocentros e hospitais. O projeto centraliza o cadastro de hospitais e bolsas de sangue, controle de estoque, requisições hospitalares, verificação de compatibilidade ABO/Rh, priorização por validade (FEFO), roteirização logística, telemetria de transporte e indicadores estatísticos da rede. A demonstração usa **dados sintéticos** de pacientes e doadores.

Projeto Integrador desenvolvido na **CESAR School**, curso de Análise e Desenvolvimento de Sistemas, 3º semestre (2026.2), integrando as disciplinas de POO, AED, Estatística, Infraestrutura de Software (SO) e Infraestrutura de Comunicação (RSD).

[Demo do Hemovia](https://18.216.26.95/) · [Frontend](https://github.com/HemovIA/hemovia-frontend) · [Grafana da demo](https://18.216.26.95/grafana/)

## Stack

- **Backend e banco** — Java 21, Spring Boot, Maven, PostgreSQL, Spring Data JPA e Flyway.
- **Frontend** — React e Vite.
- **API e entrega** — OpenAPI/Swagger, Docker Compose, GitHub Actions, Amazon Lightsail e Caddy.
- **Observabilidade** — Spring Boot Actuator, Micrometer, Prometheus, Grafana, Loki e Tempo.

## Sumário

- [Arquitetura](#arquitetura) e [Uso de IA](#uso-de-ia)
- [Início rápido](#início-rápido)
- [Entregas](#entregas)
- [Documentação técnica](#documentação-técnica)
- [Equipe](#equipe)

## Arquitetura

A API é um **monólito modular** (ADR 0001 da Parte 2) organizado por **bounded context**. Cada contexto é um pacote `com.hemovia.api.<contexto>` com as três camadas dentro dele. O planejamento completo, o mapa de contextos, o glossário e os ADRs estão em [docs/arquitetura/](docs/arquitetura/README.md).

| Contexto | Responsabilidade | Exemplos |
|---|---|---|
| `estoque` | Bolsas, entrada por doação, validade, reserva e **alocação** | `BloodBagController`, `ConfirmarReservaDeBolsas`, agregado `Alocacao` |
| `requisicoes` | Pedido do hospital e o estado dele até a entrega ou o cancelamento | `BloodRequestController`, `AllocateBloodRequest`, `ReservaConfirmadaListener` |
| `expedicao` | Malha viária, rota, carga, transporte, viagem e veículo | `RouteController`, `CalculateDeliveryRoute`, `StartTransport` |
| `identidade` | Sessão, credenciais, usuários, papéis e vínculo | `AuthController`, `Login`, `SecurityConfig` |
| `rede` | Hemocentros e hospitais da rede (contexto extra) | `HospitalController`, `ManageBloodCenters` |
| `doacao` | Doadores e chat de doação (contexto extra) | `DonorController`, `AnswerDonationQuestion` |
| `estatisticas` | Indicadores de estoque e demanda (contexto extra) | `StatisticsController`, `CalculateDemandStatistics` |
| `compartilhado` | Núcleo compartilhado: erros HTTP, configuração web, tipos sanguíneos, relógio, paginação | `GlobalExceptionHandler`, `BloodType`, `ClockProvider` |

**Camadas dentro de cada contexto**

| Camada | Pacote | O que fica ali |
|---|---|---|
| Apresentação | `<contexto>.controller` e `<contexto>.dto` | Rotas HTTP e os records de entrada e saída |
| Negócio | `<contexto>.service` e `<contexto>.model` | Casos de uso (`service.usecase`), o domínio puro (`model.domain`) e os contratos publicados (`model.contrato`) |
| Dados | `<contexto>.repository` e `<contexto>.model.entity` | Portas, adaptadores, Spring Data JPA e entidades JPA |

**Onde está o agregado.** O agregado **Alocação** fica em [`api/src/main/java/com/hemovia/api/estoque/model/domain`](api/src/main/java/com/hemovia/api/estoque/model/domain/Alocacao.java), em Java puro, sem Spring nem JPA. A raiz `Alocacao` é o único ponto de alteração: `confirmar(...)` escolhe exatamente a **Quantidade Solicitada** de bolsas elegíveis por FEFO, ou rejeita a operação inteira. As bolsas rejeitadas são as vencidas, as incompatíveis, as indisponíveis, as de outro hemocentro e as repetidas. Os objetos de valor `QuantidadeSolicitada`, `TipoSanguineo`, `Validade` e `CriteriosDeSelecao` são `record` imutáveis que validam no construtor. `ItemDeReserva` é a entidade interna.

**Comunicação entre contextos.** Nenhum contexto usa o repositório de outro. Cada contexto publica contratos em `<contexto>.model.contrato`, implementados por ele mesmo. Requisições pede a reserva ao Estoque por `ReservaDeBolsas`. O Estoque publica o evento de domínio `ReservaConfirmada` (`ApplicationEventPublisher`), e Requisições o consome com `@EventListener` para marcar o pedido como `ALLOCATED`. O fluxo de ponta a ponta é `POST /api/v1/requests/{id}/allocate` → `AllocateBloodRequest` → `ReservaDeBolsas` → `Alocacao.confirmar` → `ReservaConfirmada` → `ReservaConfirmadaListener`. Depois, a Expedição calcula e registra a rota, tudo na mesma transação (ADR 0002).

**Diferença em relação à árvore da Parte 2.** A Parte 2 propunha "camada primeiro" (`controller/{inventory,...}`). Adotamos "contexto primeiro" (`estoque/controller`, ...) para cada contexto conter as próprias camadas, como pede a rubrica, e para preparar a extração de um serviço por contexto. Também criamos os contextos extras `rede`, `doacao` e `estatisticas` e o núcleo `compartilhado`, para o que não cabia nos quatro contextos planejados. A decisão está no [ADR da feature](.spec/features/ddd-parte3/adr.md). Dívidas conhecidas: as entidades JPA ainda têm associações entre contextos (por exemplo, `Allocation` → `BloodRequest`), e as classes anteriores à Parte 3 continuam com nomes em inglês. O código novo do domínio usa os termos do glossário.

**Regras verificadas pelo ArchUnit** ([ContextosTest](api/src/test/java/com/hemovia/api/architecture/ContextosTest.java) e [ArquiteturaTest](api/src/test/java/com/hemovia/api/architecture/ArquiteturaTest.java)): toda classe fica em contexto e camada; cada contexto tem apresentação, negócio e dados; `model.domain` não importa controller, repositório, JPA nem Spring; nenhum contexto usa o repositório de outro; e as regras de camada da Parte 1 continuam valendo.

**Como rodar os testes**

| O quê | Comando, no diretório `api` |
|---|---|
| Testes unitários do domínio (sem banco nem Spring) | `./mvnw test -Dtest="AlocacaoTest,ObjetosDeValorTest"` |
| Cenário BDD (Cucumber, [alocacao.feature](api/src/test/resources/features/alocacao.feature)) | `./mvnw test -Dtest=AlocacaoCucumberTest` (exige PostgreSQL, como os testes de aceite) |
| Regras de arquitetura | `./mvnw test -Dtest="ContextosTest,ArquiteturaTest"` |
| Suíte completa, como na CI | `./mvnw -B -Pbase-entities-acceptance verify` |

**Esteira.** A cada push, a [CI/CD](.github/workflows/ci-cd.yml) roda os testes unitários, os de integração e o cenário Cucumber; um teste vermelho barra o job. Na `main`, depois dos testes verdes, a esteira publica a imagem, chama o [deploy na AWS](.github/workflows/deploy-aws-demo.yml) (commit → produção) e roda o **teste de fumaça**: a API sem sessão responde 401 em JSON e a SPA responde 200. Demo: [https://18.216.26.95/](https://18.216.26.95/).

O ciclo TDD aparece no histórico da branch `feat/ddd-parte3`: `test(estoque): ... (vermelho)` → `feat(estoque): ... (verde)` → `refactor(...)`. A especificação ([.spec/features/ddd-parte3](.spec/features/ddd-parte3/spec.md)) entrou no repositório antes do código.

## Uso de IA

Declaração conforme o PO-CESAR-021 (categoria **Condicionado**).

| Ferramenta | Finalidade | Como foi validado |
|---|---|---|
| OpenAI Codex (ChatGPT) | Parte 2: comparar o enunciado com o código, redigir a proposta, os ADRs, os diagramas e a planilha | Cruzamento com os fluxos e os testes existentes, e revisão do squad (detalhes em [docs/arquitetura](docs/arquitetura/README.md#uso-de-ia)) |
| Claude Code (Anthropic) com a skill onp-spec-driven | Parte 3: revisar a entrega contra a rubrica, especificar a feature `ddd-parte3`, escrever os testes antes do código, implementar o agregado, mover os pacotes por contexto, configurar o Cucumber e a esteira | Ciclo vermelho → verde nos commits, suíte Maven completa com PostgreSQL, ArchUnit, Cucumber, `onp-spec audit --ci` e revisão do PR pelo squad |

Todo dado usado em exemplos, testes e demonstração é sintético. Nenhum código gerado entrou sem passar pela suíte de testes e pela revisão humana.

## Início rápido

Com Docker e Docker Compose instalados, execute na raiz do backend:

```powershell
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
# Configure POSTGRES_*, JWT_SECRET (mínimo 32 caracteres), ADMIN_* e GRAFANA_ADMIN_* em .env.
docker compose up -d --build --wait api
```

O Compose da raiz sobe a API, o PostgreSQL, o Mailpit e o Tempo no projeto `hemovia-backend`. Abra o [Swagger local](http://localhost:18080/swagger-ui.html) ou confira a [prontidão da API](http://localhost:18080/readyz). Para testar a interface, siga o [guia do frontend](https://github.com/HemovIA/hemovia-frontend#executar-localmente). Para subir também o Grafana e os demais coletores, siga a seção de [observabilidade](#observabilidade-da-api-e-infraestrutura).

O PostgreSQL usa o volume `hemovia-backend_postgres_data`. Instalações que executaram o Compose antigo podem ter dados separados no volume `api_postgres_data`, que pode ser consultado antes de qualquer transferência.

Para conectar pelo DBeaver ou outro cliente PostgreSQL, use o host `127.0.0.1` e a porta padrão `5432`. Se precisar de outra porta, defina `POSTGRES_FORWARD_PORT` no `.env` da raiz e confira o mapeamento com `docker compose port postgres 5432`. O banco, o usuário e a senha são definidos por `POSTGRES_DB`, `POSTGRES_USER` e `POSTGRES_PASSWORD` nesse mesmo arquivo.

## Entregas

| Entrega | Data | Histórias e materiais | Screencast |
| --- | --- | --- | --- |
| 01 | 31/08 | [Histórias em BDD](docs/historias.md) e [protótipo Lo-Fi no Lovable](https://hemovia-lofiprototype.lovable.app/) | [Vídeo](https://youtu.be/6ujUBhdNyCA) |
| 02 | 21/09 | POOUS01 e POOUS02 | [Vídeo](https://youtu.be/npM3RlHqVcY) |
| 03 | 19/10 | POOUS03 e PI3E6-54 | [Vídeo](https://youtu.be/qHIdWBhU4DY) |
| 04 | [09/11](https://github.com/HemovIA/hemovia-backend/pull/68) | [POOUS13](https://github.com/HemovIA/hemovia-backend/issues/64) e [POOUS04](https://github.com/HemovIA/hemovia-backend/issues/6) | [Demonstração](https://www.youtube.com/watch?v=d44n4RsEXDw) · [Explicação do código](https://www.youtube.com/watch?v=TQqrf7Rikus) |

A data da Entrega 04 corresponde à integração na `main`.

<details>
<summary><b>Entrega 01 — backlog e protótipo</b></summary>

- **Cenário positivo (AED):** Dado uma bolsa BAG-999 com validade em dia, quando inserida, então é adicionada e localizável com complexidade O(n).
- **Cenário negativo (AED):** Dado uma lista populada, quando tenta-se remover BAG-000 (inexistente), então retorna falso/exceção sem corromper a lista.

O documento de BDD reúne exemplos das cinco disciplinas. O [catálogo de diagramas](diagramas/README.md) complementa os cenários com fluxos e transições.

</details>

<details>
<summary><b>Entrega 02 — doação e validade de bolsas</b></summary>

Essas histórias contemplam o cadastro de doações e o registro das bolsas de sangue, incluindo a associação com a doação, o controle de validade e a estrutura inicial do fluxo de estoque do sistema.

**Funcionalidades entregues**

- Cadastro de doação via API REST
- Cadastro de bolsas de sangue com dados de tipo sanguíneo, fator Rh, componente, data de coleta e validade
- Associação de uma doação com uma bolsa de sangue
- Persistência com Spring Data JPA + PostgreSQL
- Estrutura de service/controller/repository para a camada de negócio
- Configuração inicial de segurança para ambiente de desenvolvimento
- Migration inicial do banco para criar as tabelas de `person`, `blood_bags` e `donations`

</details>

<details>
<summary><b>Entrega 03 — hospitais, usuários e autenticação</b></summary>

- **POOUS03** — gestão do cadastro de hospitais.
- **PI3E6-54** — cadastro de usuários e login.
- Inclusão do pgAdmin como ferramenta opcional no Docker Compose.

O acompanhamento de correções fica no [GitHub Issues](https://github.com/HemovIA/hemovia-backend/issues).

</details>

<details>
<summary><b>Entrega 04 — detalhes e confirmações</b></summary>

#### [POOUS13 — Gestão do Cadastro de Hemocentros](https://github.com/HemovIA/hemovia-backend/issues/64)

**Cartão:** Como administrador, quero cadastrar, consultar, atualizar e excluir hemocentros com sua localização para manter o cadastro operacional e preservar o histórico.

**Conversa:** O cadastro registra nome, cidade, latitude e longitude. Usuários autenticados com um papel de negócio podem consultar hemocentros ativos. Somente administradores podem criar, atualizar e excluir. A exclusão preenche `deleted_at` e preserva os vínculos históricos.

**Confirmação:**

- **Dado** um administrador autenticado e dados válidos, **quando** ele cadastra e atualiza um hemocentro, **então** a criação retorna `201` com o ID e a atualização retorna `200`, preservando o ID e gravando os novos dados.
- **Dado** um hemocentro com vínculos existentes, **quando** um administrador o exclui, **então** a API retorna `204`, retira o centro das consultas do cadastro e mantém o registro e seus vínculos no banco.

#### [POOUS04 — Emissão de Requisições Hospitalares](https://github.com/HemovIA/hemovia-backend/issues/6)

**Cartão:** Como profissional de um hospital, quero solicitar hemocomponentes informando o tipo sanguíneo, o fator Rh, o componente, a quantidade, a prioridade e o prazo de entrega para suprir demandas médicas urgentes.

**Conversa:** O hospital solicitante é identificado pela sessão do profissional. Toda nova requisição válida é registrada com status inicial `PENDING`.

**Confirmação:**

- **Dado** um profissional autorizado que solicita quatro bolsas de plaquetas A+ com prioridade alta e prazo de seis horas, **quando** ele envia a requisição a `POST /api/v1/requests`, **então** a API retorna `201`, o ID para acompanhamento e o status `PENDING`.
- **Dado** um pedido com os demais dados válidos, **quando** o profissional envia quantidade nula, zero ou negativa, **então** a API retorna `400` e não grava a requisição.

</details>

## Documentação técnica

- [Arquitetura e especificações](#arquitetura-e-especificações)
- [Documentação interativa da API](#documentação-interativa-da-api) e [consultas operacionais](#consultas-operacionais)
- [Testes do backend](#testes-do-backend)
- [Rotas](#rotas-na-rede-cadastrada--aedus04-e-poous07), [transporte](#transporte-e-entrega--poous09-e-poous11) e [estatísticas](#estatísticas-de-estoque-e-demanda--estus01-e-estus02)
- [Observabilidade](#observabilidade-da-api-e-infraestrutura) e [deploy da demo](#deploy-da-demo-na-aws)

### Arquitetura e especificações

Consulte o [diagrama do deploy atual](docs/arquitetura/diagramas/deploy-atual.md), o [catálogo de diagramas por história](diagramas/README.md) e o [planejamento de arquitetura](docs/arquitetura/README.md).

As especificações e tarefas de cada funcionalidade ficam em [`.spec/features`](.spec/features/). As provas dos critérios de aceite ficam em [`.spec/verification`](.spec/verification/).

#### Ferramenta de especificação

As especificações são escritas e auditadas com a skill [onp-spec-driven](https://github.com/onovoprogramador/onp-spec-driven). A skill não é versionada neste repositório: cada pessoa instala a variante do agente que usa. Na raiz do backend, com Node.js 18 ou superior, execute o comando do seu agente:

```powershell
npx @onovoprogramador/onp-spec init --agents claude
```

```powershell
npx @onovoprogramador/onp-spec init --agents codex
```

A instalação cria a skill em `.claude/skills/onp-spec-driven/` (Claude Code) ou em `.agents/skills/onp-spec-driven/` (Codex). As duas pastas estão no `.gitignore`. A instalação preserva `.spec/` e `onpspec.config.json`, que continuam versionados. Nos comandos deste README, `$onp` indica o motor instalado. Defina a variável conforme o agente:

```powershell
$onp = '.claude/skills/onp-spec-driven/scripts/onp-spec.mjs'   # Claude Code; no Codex use .agents/skills/...
```

Os scripts em `scripts/spec-java/` localizam o motor em qualquer uma das duas pastas.

### Organização do backend

O código fica em pacotes por bounded context, cada um com as camadas `controller`, `dto`, `service`, `model` e `repository`; veja [Arquitetura](#arquitetura). Um controller recebe e devolve DTOs e chama o caso de uso. O caso de uso coordena a operação e usa o domínio, as portas do próprio contexto e os contratos publicados por outros contextos. O ArchUnit verifica a distribuição do código e as dependências.

- Coloque o caso de uso em `<contexto>/service/usecase`, com uma classe por operação com regras próprias, como `CreateHospital`. Agrupe as operações de um mesmo cadastro em classes como `ManageBloodCenters`.
- Use `record` para os DTOs. Os DTOs HTTP ficam em `dto.request` e `dto.response`; os dados internos ficam em `dto.internal`.
- Regras de negócio novas entram no domínio puro (`model.domain`), testadas sem Spring.
- Para usar dados de outro contexto, dependa do contrato em `<outro>.model.contrato`, nunca do repositório dele.
- O mapa de quais classes foram movidas na Parte 3 fica em [scripts/spec-java/mapa-contextos.json](scripts/spec-java/mapa-contextos.json).

### Modelo persistente: entidades base

O modelo do ciclo de hemocomponentes é persistido em PostgreSQL com UUIDs, enums gravados por nome, datas civis em `LocalDate` e instantes operacionais em `Instant`. A documentação completa de entidades, associações, unidades e limites está em [modelo-entidades.md](.spec/features/finalizando-entidades-base/modelo-entidades.md).

Compatibilidade dos contratos atuais:

- Uma doação expõe `bloodBags` como coleção completa. O campo legado `bloodBag` só é preenchido quando há exatamente uma bolsa; para mais de uma ele é `null`.
- `donorId` recebido no cadastro legado de bolsa é resolvido para `Person`; um ID inexistente falha e não cria uma bolsa sem rastreabilidade.
- Respostas públicas de autenticação e de domínio usam DTOs e não incluem senha; entidades JPA não são retornadas diretamente.

Para a verificação de aceitação em PostgreSQL isolado, com dependências Maven já em cache, execute:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts/spec-java/test-postgres.ps1 -Verify
node $onp verify finalizando-entidades-base
node $onp audit --ci
```

Os dois últimos comandos só devem ser considerados aprovados quando terminarem com exit code `0`; veja as limitações e evidências reais em [resultado-validacao.md](.spec/features/finalizando-entidades-base/resultado-validacao.md).

### Cadastro público de doadores

Na tela de login, selecione **Criar conta** e informe um e-mail. O link recebido fica válido por 30 minutos. Após abri-lo, informe nome, CPF e senha. A conta é criada com o papel `DOADOR` e pode entrar pelo mesmo formulário de login.

Quando o CPF e o e-mail confirmado correspondem a um cadastro de doador, a nova conta é vinculada a esse cadastro. Se o CPF já existir e o e-mail estiver ausente ou divergente, a pessoa precisa atualizar seus dados com o hemocentro. Para CPF sem cadastro de doador, a conta é criada sem vínculo.

Para enviar por um provedor SMTP, configure `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, `SMTP_PASSWORD` e `REGISTRATION_EMAIL_FROM` no ambiente da API. Configure `SMTP_AUTH` e `SMTP_STARTTLS` conforme o provedor. O Compose local desabilita ambos por padrão para usar o Mailpit. Em produção, defina `REGISTRATION_FRONTEND_URL` com a URL HTTPS do frontend.

A interface obtém a proteção CSRF em `GET /api/v1/auth/csrf` e envia `X-XSRF-TOKEN` ao solicitar `POST /api/v1/auth/register` e concluir `POST /api/v1/auth/register/confirm`. Os endpoints respondem com `202` e `201`, respectivamente.

#### Testar o cadastro com Mailpit

O Compose da raiz captura os e-mails na [caixa de entrada local do Mailpit](http://127.0.0.1:8025). Abra o [frontend local](http://localhost:5173/), selecione **Criar conta** e use um endereço de teste. O link de confirmação aparece no Mailpit.

- **API executada na máquina**. Inicie o banco e o Mailpit com `docker compose up -d --wait postgres mailpit`. Use em `api/.env` os valores de Mailpit definidos em `api/.env.example`. O SMTP local é `127.0.0.1:1025`.
- **API executada no Compose**. Suba os serviços com `docker compose up -d --build --wait api`. A API usa `mailpit:1025` na rede do Compose por padrão. Se usar um provedor externo, defina o host, a porta, a autenticação e o STARTTLS desse provedor no `.env` da raiz.

Se o frontend estiver em outra origem, ajuste `REGISTRATION_FRONTEND_URL` para gerar o link correto e inclua essa origem em `CORS_ALLOWED_ORIGINS`. A caixa de entrada e a porta SMTP são acessíveis pela máquina local.

### Chat de doação de sangue

O endpoint `POST /api/v1/donation-chat/messages` exige a sessão de um usuário `DOADOR` e o token CSRF em `X-XSRF-TOKEN`. A requisição leva até nove mensagens recentes. A resposta usa orientações revisadas e links oficiais do catálogo em [api/src/main/resources/donation-chat/catalog.json](api/src/main/resources/donation-chat/catalog.json). A API não grava o histórico da conversa.

Para habilitar o assistente, execute o [Ollama em modo local](https://docs.ollama.com/faq#how-do-i-disable-ollamas-cloud-features) com `OLLAMA_NO_CLOUD=1` e instale o modelo com `ollama pull qwen2.5:7b`. Defina `DONATION_CHAT_ENABLED=true` no `.env` da raiz para o Compose ou em `api/.env` para o Maven, e reinicie a API. Defina `DONATION_CHAT_OLLAMA_URL` com a origem alcançável pela API. No Docker Desktop, o padrão do Compose é `http://host.docker.internal:11434`. Para escolher outro modelo local, configure `DONATION_CHAT_OLLAMA_MODEL`.

Com o chat desabilitado ou o Ollama indisponível, o endpoint responde com HTTP 503. A seção [Fontes oficiais do chat](.spec/features/chat-com-ia/fontes.md) registra as referências para manutenção do catálogo.

### Documentação interativa da API

Com o Compose iniciado, acesse o [Swagger UI](http://localhost:18080/swagger-ui.html) e o [documento OpenAPI](http://localhost:18080/v3/api-docs). Com Maven, acesse o [Swagger UI](http://localhost:8080/swagger-ui.html) e o [documento OpenAPI](http://localhost:8080/v3/api-docs) na porta `8080`. No desenvolvimento local, a documentação pode ser aberta sem sessão. Na demo pública, o Swagger está desabilitado na configuração do deploy. O endpoint `/auth/me` exige JWT e as outras rotas mantêm a política atual descrita no próprio documento.

#### Executar a API com Maven

- JDK 21 e Docker com Docker Compose.
- PostgreSQL 16, iniciado pelo Compose da raiz. No `api/.env`, use as mesmas credenciais de banco do `.env` da raiz, `POSTGRES_HOST=127.0.0.1` e `POSTGRES_PORT=5432`. Se tiver definido outra porta em `POSTGRES_FORWARD_PORT`, use a mesma em `POSTGRES_PORT`.
- Flyway habilitado; a aplicação aplica as migrações no startup. Dados legados incompatíveis podem interromper o startup com diagnóstico; Swagger não corrige nem transforma esses dados.

No PowerShell, a partir da raiz do repositório:

```powershell
if (-not (Test-Path api/.env)) { Copy-Item api/.env.example api/.env }
# Preencha as variáveis POSTGRES_*, JWT_SECRET (mínimo 32 caracteres) e ADMIN_* em api/.env.
# Para HTTP local, defina COOKIE_SECURE=false.
docker compose up -d --wait postgres mailpit
Set-Location api
.\mvnw.cmd spring-boot:run
```

Para usar o pgAdmin, preencha as variáveis `PGADMIN_DEFAULT_*` no `.env` da raiz, rode `docker compose --profile tools up -d pgadmin` e acesse [localhost:5050](http://127.0.0.1:5050). Use `postgres` como host do banco no pgAdmin.

Para habilitar explicitamente a documentação, defina `HEMOVIA_API_DOCS_ENABLED=true`; esse também é o padrão. Para desabilitá-la, defina `HEMOVIA_API_DOCS_ENABLED=false`; a mesma opção desabilita `/v3/api-docs`, sua configuração e a Swagger UI.

#### Autenticação no Swagger

1. Configure `ADMIN_NAME`, `ADMIN_EMAIL`, `ADMIN_CPF` e `ADMIN_PASSWORD` para criar o primeiro administrador na inicialização.
2. Execute `POST /api/v1/auth/login` com `identifier` (e-mail ou CPF) e `password`. O navegador recebe os cookies HttpOnly de sessão.
3. Consulte `/api/v1/auth/me`. As rotas de negócio exigem sessão e papel autorizado; novos usuários são criados pelo administrador em `/api/v1/users`.
4. Antes de escritas, consulte `/api/v1/auth/csrf` e envie o valor do cookie `XSRF-TOKEN` no header `X-XSRF-TOKEN`.

A autenticação usa cookies do navegador; o botão **Authorize** não é usado para colar JWT. Em HTTP local, configure `COOKIE_SECURE=false`. O servidor OpenAPI já contém `/api/v1`.

Não use dados pessoais ou credenciais reais nos exemplos. O documento reflete os controllers e DTOs existentes; ele não cria endpoints para entidades sem controller.

#### Cancelamento de requisições hospitalares — POOUS10

Um profissional com papel `HOSPITAL` pode cancelar uma requisição do próprio hospital em `PENDING` ou `ALLOCATED` com `POST /api/v1/requests/{id}/cancel`, sem corpo. A resposta `200` contém `id` e `status: CANCELLED`. O cancelamento libera as bolsas reservadas e preserva a alocação e seus itens como histórico: a alocação fica `CANCELLED`, os itens ficam `RELEASED` com o horário de liberação e as bolsas voltam a `AVAILABLE`.

Para testar no Swagger, siga a autenticação acima, abra a operação de cancelamento, informe o ID da requisição e preencha o header `X-XSRF-TOKEN` com o valor do cookie `XSRF-TOKEN`. Pedidos em trânsito, entregues ou já cancelados retornam `422`; requisições inexistentes ou de outro hospital retornam `404`.

O cancelamento e a alocação usam o mesmo bloqueio da requisição. A liberação acontece em uma única transação; uma falha de gravação desfaz todas as alterações. [História e critérios de aceite](https://github.com/HemovIA/hemovia-backend/issues/12).

### Consultas operacionais

Com sessão autenticada, `GET /api/v1/requests`, `/api/v1/transports` e `/api/v1/hospitals` retornam `content`, `page`, `size`, `totalElements` e `totalPages`. Os detalhes usam `GET` no mesmo caminho com `/{id}`. A paginação começa em zero, usa 20 itens por padrão e aceita tamanhos de 1 a 100. A ordenação é data de criação decrescente para requisições, início decrescente para transportes e nome crescente para hospitais; empates usam identificador crescente.

Requisições aceitam `status`, `hospitalId`, `bloodType`, `rhFactor`, `component` e `priority`; transportes aceitam `status`, `requestId` e `vehicleId`; hospitais aceitam trechos `name` e `city` sem distinção entre maiúsculas e minúsculas. Os filtros são combinados entre si e com o vínculo da sessão antes da contagem e paginação. ADMIN vê todos os recursos; HOSPITAL vê seu hospital e os pedidos e viagens vinculados; HEMOCENTRO vê hospitais, pedidos pendentes ou que alocou e viagens de suas alocações; TRANSPORTADOR vê viagens de seu veículo e pedidos associados, sem acesso ao cadastro de hospitais. Detalhes fora do vínculo retornam 404. As consultas usam rota persistida, sem calcular nova rota.

### Testes do backend

Execute `./mvnw test` no diretório `api`. No Windows, use `.\mvnw.cmd test`. A [CI do backend](.github/workflows/ci-cd.yml) usa PostgreSQL 16 e executa `./mvnw -B -Pbase-entities-acceptance verify` com a configuração do banco definida no workflow.

### Rotas na rede cadastrada — AEDUS04 e POOUS07

O [OSRM](https://project-osrm.org/) fornece trajetos de ruas com dados do [OpenStreetMap](https://www.openstreetmap.org/copyright). A prévia para um destino e a alocação podem usar as coordenadas do cadastro mesmo sem ligações na malha. Quando já existe uma rota na malha cadastrada, o cálculo de um destino pode reutilizá-la.

Para uma viagem com várias paradas, a expedição abre **Planejar viagem**, seleciona as requisições alocadas e escolhe veículo, motorista, horário, tempo de entrega por hospital e retorno opcional. A API usa a matriz de tempos do OSRM, considera os prazos e oferece a ordem das paradas. O limite padrão é de oito hospitais, configurável de um a nove em `hemovia.routing.trip-max-stops`.

O motorista entra com uma conta `TRANSPORTADOR` ativa vinculada ao veículo e atribuída à viagem. Confirma cada entrega no roteiro, e o estoque registra a baixa apenas das bolsas daquela parada. Com retorno opcional ativo, o veículo é liberado quando o motorista confirma a chegada ao hemocentro. O cadastro do hospital aceita o endereço de entrega opcional. Na ausência dele, o roteiro mostra as coordenadas e abre a navegação para o ponto cadastrado.

1. Autentique-se como `ADMIN`, obtenha o CSRF e cadastre o ponto de origem em `POST /api/v1/route-graph/nodes`:

```json
{"name":"Origem","bloodCenterId":"<id-do-hemocentro>"}
```

2. Cadastre o destino na mesma operação:

```json
{"name":"Destino","hospitalId":"<id-do-hospital>"}
```

Ao vincular um cadastro, omita `latitude` e `longitude`: o servidor copia as coordenadas do recurso. Para um cruzamento, envie `name`, `latitude` e `longitude`, sem os campos de vínculo. Guarde os IDs dos pontos retornados; são diferentes dos IDs do hospital e do hemocentro.

3. Cadastre a ligação em `POST /api/v1/route-graph/edges`, usando os IDs dos pontos:

```json
{"fromNodeId":"<id-do-ponto-de-origem>","toNodeId":"<id-do-ponto-de-destino>"}
```

O servidor consulta o OSRM para obter tempo, distância e geometria. Não informe pesos manualmente. Cada ligação é direcional; cadastre também a ligação inversa se precisar da viagem de volta. Use os GETs de `/route-graph/nodes` e `/route-graph/edges` para consultar a malha.

4. Autentique-se como `HEMOCENTRO` vinculado à origem e envie uma prévia a `POST /api/v1/routes/calculate`:

```json
{
  "hospitalId":"<id-do-hospital>",
  "component":"RED_BLOOD_CELLS",
  "deliveryDeadline":"2030-12-31T18:00:00Z"
}
```

Substitua o prazo pelo instante futuro do seu teste. A prévia não grava rota nem reserva estoque. Nas operações POST, envie o cookie da sessão e o header `X-XSRF-TOKEN`, conforme as instruções de autenticação no Swagger.

5. Com uma requisição pendente do hospital e estoque compatível, execute `POST /api/v1/requests/{id}/allocate`. A resposta mantém os campos anteriores e acrescenta `route`, com ID da rota, vértices, distância em quilômetros, duração em segundos e geometria GeoJSON. Se não houver caminho ou a chegada ultrapassar o prazo, retorna `422 INVALID_ROUTE` e desfaz a reserva inteira. O cancelamento preserva o histórico da rota.

O GeoJSON usa pares `[longitude, latitude]`; o perfil considerado é o de carro. Os custos e trajetos são snapshots dos trechos consultados no cadastro, sem atualização automática ou trânsito em tempo real. A seleção é ótima dentro da rede cadastrada; não pesquisa todas as ruas fora dela. Esta entrega oferece cadastro e listagem da malha e mantém a alocação restrita a hemácias.

O endereço do serviço é configurável por `ROUTING_BASE_URL`. O servidor público de demonstração é destinado a uso não comercial razoável, limita consultas a uma por segundo e não oferece garantia de disponibilidade. [Política do servidor](https://github.com/Project-OSRM/osrm-backend/wiki/Demo-server). Falha do provedor no cadastro retorna `503 ROUTING_PROVIDER_UNAVAILABLE`, sem ligação parcial.

O limite de plaquetas na prévia é a regra didática do backlog: 60 minutos por padrão, configurável em segundos por `ROUTING_PLATELETS_MAX_SECONDS`. O transporte reutiliza a rota associada à alocação, conforme o fluxo abaixo.

### Transporte e entrega — POOUS09 e POOUS11

Pré-requisito: uma requisição alocada com rota, conforme o roteiro anterior. A viagem transporta o lote inteiro de uma alocação. A frota é compartilhada, e a capacidade de cada veículo é medida em bolsas.

1. Como `ADMIN`, cadastre um veículo em `POST /api/v1/vehicles`:

```json
{"code":"HEMOVIA-01","capacity":20}
```

Guarde o `id` retornado. `GET /api/v1/vehicles` lista a frota por código e está disponível aos quatro papéis de negócio. O código é único e a capacidade precisa ser positiva.

2. Como `HEMOCENTRO` vinculado à origem da alocação, envie `POST /api/v1/transports/start`:

```json
{"allocationId":"<id-da-alocacao>","vehicleId":"<id-do-veiculo>"}
```

A resposta `201` contém o `id` do transporte, `allocationId`, `requestId`, `routeId`, `vehicleId`, `status: IN_TRANSIT`, `startedAt` e `completedAt: null`. O pedido, a alocação, os itens e as bolsas passam juntos para `IN_TRANSIT`. A rota existente é preservada; sua janela de chegada é validada novamente no instante da saída. Não é feita outra consulta ao OSRM.

Veículo ocupado retorna `409 VEHICLE_UNAVAILABLE`. Capacidade insuficiente, pedido sem alocação válida, lote inconsistente ou viagem repetida retornam `422`; rota ausente ou prazo inviável retorna `422 INVALID_ROUTE`. A operação não modifica parcialmente o estoque. Uma requisição em trânsito não pode ser cancelada.

3. Como `HOSPITAL` vinculado ao destino, envie `POST /api/v1/transports/{id}/complete`, usando o ID do transporte, sem corpo.

A resposta `200` mantém os identificadores e `startedAt`, passa o status para `DELIVERED` e registra `completedAt` em UTC. Pedido, alocação, itens e bolsas ficam `DELIVERED`. O veículo pode iniciar outra viagem; as bolsas entregues não voltam ao estoque disponível. Uma segunda confirmação ou uma viagem não iniciada retorna `422`.

Em todos os POSTs, envie o cookie da sessão e o header `X-XSRF-TOKEN` obtido em `GET /api/v1/auth/csrf`. Ao trocar de usuário, use o CSRF da sessão atual. Papel incompatível retorna `403`; alocação de outro hemocentro ou transporte de outro hospital retorna `404`.

Este fluxo registra saída e recebimento. Ingestão de GPS, temperatura e alertas será desenvolvida nas histórias de telemetria. A migração V16 impede duas viagens em trânsito no mesmo veículo, preservando o histórico de viagens encerradas.

### Estatísticas de estoque e demanda — ESTUS01 e ESTUS02

Autentique-se como `ADMIN` ou `HEMOCENTRO` no Swagger. Os dois endpoints abaixo consultam a rede inteira com o cookie da sessão; são GETs e não exigem o header CSRF. `HOSPITAL` e `TRANSPORTADOR` recebem `403`, e sessão ausente recebe `401`.

1. Consulte `GET /api/v1/statistics/inventory`.

O resumo retorna `totalBags`, a data UTC de referência e três distribuições: `byBloodType` (oito tipos ABO/Rh), `byComponent` (cinco componentes) e `byBloodTypeAndComponent` (quarenta combinações). Cada uma contém contagens e `percentage` entre 0 e 100. Categorias sem bolsas também aparecem com zero.

Para um teste simples, cadastre três bolsas disponíveis em um hemocentro ativo: uma O+ de hemácias, uma A+ de plaquetas e uma AB- de plasma, todas com validade posterior ao dia UTC atual. Use `POST /api/v1/blood-bags`, informando `bloodCenterId`, `bloodTypeEnum`, `rhFactor`, `component`, `status`, `collectionDate` e `expirationDate`. Com apenas essas bolsas elegíveis, o total será 3. Os percentuais são rateados para somar 100,00% em cada distribuição: uma divisão em três partes iguais aparece como 33,34%, 33,33% e 33,33%, com desempate pela ordem dos enums.

O estoque considera apenas bolsas `AVAILABLE`, sem reserva ativa, de centros ativos e com validade posterior a hoje UTC. Bolsas que vencem hoje, bolsas sem hemocentro, reservadas, em trânsito, entregues ou descartadas não entram no resumo. A consulta não muda esses estados. Se não houver estoque elegível, as categorias permanecem no JSON com contagens e percentuais zero.

2. Consulte `GET /api/v1/statistics/demand`. Opcionalmente, informe `from` e/ou `to` no Swagger, usando instantes como `2026-11-01T00:00:00Z` e `2026-12-01T00:00:00Z`, ajustados ao seu teste.

O período considera o instante de emissão (`createdAt`): `from` é inclusivo e `to` é exclusivo. Sem limites, consulta todo o histórico. Cada requisição não cancelada é uma observação, inclusive pedidos ainda pendentes; requisições `CANCELLED` são excluídas. `from >= to` e datas malformadas retornam `400`.

Emita três requisições, de 10, 20 e 30 bolsas, pelos profissionais dos hospitais A, B e C conforme o fluxo da POOUS04. Para um período que contenha somente essas emissões, `overall` retorna:

| Campo | Resultado |
|---|---:|
| `requestCount` | 3 |
| `totalBags` | 60 |
| `mean` e `median` | 20,00 |
| `populationVariance` | 66,67 |
| `populationStandardDeviation` | 8,16 |
| `sampleVariance` | 100,00 |
| `sampleStandardDeviation` | 10,00 |

`byHospital` traz as mesmas métricas separadas por hospital. Se um hospital emitir várias requisições, cada uma mantém seu peso no cálculo; o total por hospital não substitui as observações individuais. Hospitais sem requisições no período não aparecem nessa lista.

As métricas populacionais dividem por `n`; as amostrais, por `n - 1`. Médias, medianas e desvios são medidos em bolsas; variâncias, em bolsas ao quadrado. Os decimais têm duas casas. Com menos de duas requisições, as dispersões são zero e `insufficientSample: true` vem acompanhado de `warning`. No histórico vazio, todas as métricas são zero e `byHospital` é uma lista vazia. Essa convenção evita divisões por zero e não indica erro na consulta.

### Observabilidade da API e infraestrutura

A demonstração usa a API Java com dados sintéticos. O Compose provisiona Prometheus, Grafana, Loki, Tempo, Alloy, Node Exporter e cAdvisor. O diagrama e as provas datadas estão no [relatório de observabilidade](docs/observabilidade/relatorio.pdf) e em [evidências](docs/observabilidade/evidencias/).

Na raiz do backend, copie `.env.example` para `.env`, configure PostgreSQL, `JWT_SECRET`, os campos `ADMIN_*` e credenciais administrativas do Grafana. Defina também `GRAFANA_VIEWER_USER` e `GRAFANA_VIEWER_PASSWORD` no ambiente local e crie a conta com papel Viewer em **Administration → Users and access → Users**. Guarde as credenciais no arquivo local ignorado pelo Git.

```powershell
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
# Edite .env com valores próprios antes de iniciar.
docker compose up -d --build
node --env-file=.env scripts/observabilidade/carga.mjs --loop
```

A carga cria dados sintéticos e permanece em execução até Ctrl+C. Confira `docker compose ps`, o probe [http://localhost:18080/readyz](http://localhost:18080/readyz), os alvos [http://localhost:19090/targets](http://localhost:19090/targets) e o Grafana em [http://localhost:13000](http://localhost:13000). Os serviços publicados pelo Compose escutam apenas em localhost. A porta de gerenciamento 8081 é interna; Prometheus consulta `/actuator/prometheus` na rede Docker. Consulte `http_server_requests_seconds_count`, `http_server_requests_seconds_bucket`, `jvm_memory_used_bytes`, `hikaricp_connections_active`, `hemovia_doacoes_registradas_total` e `hemovia_requisicoes_emitidas_total` no Prometheus. Os dashboards provisionados são **Hemovia — Aplicação** e **Hemovia — Infraestrutura**.

Para conferir o endpoint interno a partir do contêiner da API, execute:

```powershell
docker compose exec -T api wget -qO- http://127.0.0.1:8081/actuator/prometheus
```

O health check da API no Docker Compose usa `/readyz`. Na demo da AWS, o script de publicação verifica esse endpoint localmente na VM antes de confirmar a versão.

Para reproduzir a correlação em uma sessão com acesso ao Explore, consulte Loki com `{application="hemovia-api"} |= "Requisicao de sangue processada"` e abra o campo derivado `traceId` para ver o mesmo trace no Tempo. Para diagnóstico operacional, use `docker compose logs api`, `docker compose logs alloy` e `docker compose logs prometheus`.

Para a avaliação, abra o [Grafana da demo na AWS](https://18.216.26.95/grafana/) com a conta Viewer. Na instância Lightsail, o Caddy publica o Grafana por HTTPS e o Prometheus e o Actuator ficam restritos ao ambiente interno. Compartilhe as credenciais do Viewer pelo Classroom e confirme a janela de disponibilidade com o professor. Durante a apresentação e a correção, execute a carga sintética no host da API e confira se os dashboards exibem dados recentes.

Para verificar a entrega local após configurar a conta Viewer:

```powershell
$env:HEMOVIA_OBS_VERIFY='true'
node --env-file=.env $onp verify observabilidade
```

#### Pré-requisitos e portas da demonstração

Use Docker Engine Linux rootful ou Docker Desktop com contêineres Linux, Docker Compose, Node.js 22 e Python com `pypdf` para a verificação documental. Caso o Python com `pypdf` não esteja no PATH, configure `$env:HEMOVIA_PDF_PYTHON='C:\caminho\para\python.exe'` antes do comando de verificação.

| Serviço | Porta interna | Acesso publicado local |
|---|---:|---|
| API / gerenciamento | 8080 / 8081 | 18080 / não publicado |
| PostgreSQL | 5432 | 5432 por padrão, configurável por `POSTGRES_FORWARD_PORT` |
| Mailpit HTTP / SMTP | 8025 / 1025 | 8025 / 1025 |
| pgAdmin (perfil `tools`) | 80 | 5050 |
| Prometheus | 9090 | 19090 |
| Grafana | 3000 | 13000 |
| Loki | 3100 | não publicado |
| Tempo HTTP / OTLP | 3200 / 4318 | não publicado |
| Node Exporter | 9100 | rede do host Docker |
| cAdvisor | 8080 | não publicado |
| Alloy | 12345 | não publicado |

**Legenda.** “Não publicado” indica que a porta é acessível pela rede do Docker Compose, sem mapeamento para `localhost`.

### Deploy da demo na AWS

A demonstração roda em uma instância Lightsail em `us-east-2`. O GitHub Actions publica o frontend e a API em uma mesma versão, identificada pelos dois commits. Para publicar, os dois commits da `main` precisam ter passado na CI.

1. No repositório do backend, abra **Actions → Deploy AWS Demo → Run workflow**, selecione `main` e inicie a publicação.
2. Confira os commits no resumo do workflow e o sucesso da verificação de saúde. Abra a [demo do Hemovia](https://18.216.26.95/) e o [Grafana](https://18.216.26.95/grafana/).
3. Para voltar à versão anterior, abra **Actions → Rollback AWS Demo → Run workflow** e selecione `main`. A recuperação usa a versão anterior guardada na VM e preserva os volumes do Compose.

O workflow usa credenciais temporárias do IAM por OIDC. A stack [AWS CI/CD](deploy/lightsail/aws-cicd.json) define a função, o bucket privado e o documento Systems Manager. As variáveis do repositório do backend são `HEMOVIA_AWS_ROLE_ARN`, `HEMOVIA_RELEASE_BUCKET`, `HEMOVIA_SSM_DOCUMENT` e `HEMOVIA_SSM_NODE`. A VM executa o script [release.sh](deploy/lightsail/release.sh) e usa o `.env` do ambiente.

O [diagrama de publicação](docs/arquitetura/diagramas/deploy-atual.md) mostra como a CI, o pacote da versão e a VM se conectam.

## Equipe

| Nome | E-mail |
|---|---|
| Alice Sena | [amsp@cesar.school](mailto:amsp@cesar.school) |
| Abraão Santos | [afs6@cesar.school](mailto:afs6@cesar.school) |
| Cecília Lopes | [cvls@cesar.school](mailto:cvls@cesar.school) |
| Matheus do Nascimento Vaz | [mngv@cesar.school](mailto:mngv@cesar.school) |
| Emily Raquel |  [emrs@cesar.school](mailto:emrs@cesar.school) |
| Vinicius Wagner | [vwgg@cesar.school](mailto:vwgg@cesar.school) |
