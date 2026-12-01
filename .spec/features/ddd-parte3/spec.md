<!-- onp-spec:documentation-contract=v1 -->

# Spec: Alocar bolsa compatível com DDD em código (Parte 3)

> feature: ddd-parte3
> status: auditada

## Contexto

A Parte 2 planejou os bounded contexts, o agregado Alocação e o cenário Gherkin AC-031. Esta feature leva esse plano ao código. A API passa a ter um pacote por contexto, com as três camadas dentro de cada um. O agregado `Alocacao` fica em Java puro e protege as invariantes da reserva. O cenário Gherkin roda com Cucumber na esteira. Estoque publica `ReservaConfirmada`, e Requisições consome o evento. A esteira publica a `main` na demo e roda um teste de fumaça. O público é o squad Hemovia e a banca da disciplina Infraestrutura de Software. Os dados são sintéticos.

## Linguagem

Os termos seguem o glossário da Parte 2 (`docs/arquitetura/README.md`): Bolsa, Validade, Reserva, FEFO, Requisição, Alocação, Item de Reserva, Quantidade Solicitada, Critérios de Seleção, Tipo Sanguíneo e Hemocentro.

## Histórias

### US-050 — Alocação protege as invariantes da reserva

Como operadora do hemocentro, quero que a alocação só seja confirmada com todas as bolsas elegíveis em ordem FEFO, para que nenhuma requisição receba uma reserva parcial, vencida ou incompatível.

#### AC-158 — Estoque suficiente confirma exatamente a quantidade solicitada por FEFO

- **Dado** uma alocação pendente para 2 bolsas de hemácias A positivo no hemocentro H, com data de referência D
- **Quando** a raiz `Alocacao` confirma a reserva com 3 bolsas elegíveis de validades diferentes
- **Então** a alocação fica confirmada com exatamente 2 itens de reserva, que são as 2 bolsas que vencem primeiro, sem banco nem Spring

#### AC-159 — Estoque elegível insuficiente rejeita a alocação sem reserva parcial

- **Dado** uma alocação pendente para 5 bolsas AB negativo
- **Quando** a raiz recebe apenas 2 bolsas elegíveis
- **Então** a operação é rejeitada como estoque insuficiente, a alocação continua pendente e não guarda nenhum item de reserva

#### AC-160 — Bolsa repetida, vencida, incompatível, indisponível ou de outro hemocentro é rejeitada

- **Dado** uma alocação pendente com critérios de seleção definidos
- **Quando** a raiz recebe uma bolsa repetida, vencida na data de referência, de tipo incompatível, fora do estado disponível ou de outro hemocentro
- **Então** essa bolsa não entra na alocação; se não sobrarem bolsas elegíveis suficientes, a operação é rejeitada como estoque insuficiente; uma bolsa repetida na lista é rejeitada como operação inválida

#### AC-161 — A raiz é o único ponto de alteração da alocação

- **Dado** uma alocação já confirmada
- **Quando** alguém tenta confirmá-la de novo ou alterar a lista de itens de reserva por fora da raiz
- **Então** a raiz rejeita a nova confirmação e a lista exposta é somente leitura

### US-051 — Objetos de valor validam e não mudam

Como desenvolvedora do squad, quero objetos de valor imutáveis que validam os dados no construtor, para que valores inválidos não cheguem ao agregado.

#### AC-162 — Quantidade, tipo sanguíneo, validade e critérios rejeitam valores inválidos

- **Dado** os objetos de valor `QuantidadeSolicitada`, `TipoSanguineo`, `Validade` e `CriteriosDeSelecao`
- **Quando** recebem quantidade zero ou negativa, grupo ABO ou fator Rh ausente, data de validade ausente ou critérios incompletos
- **Então** o construtor rejeita o valor; valores válidos são `record` imutáveis e comparados por valor (`TipoSanguineo` responde a compatibilidade ABO/Rh e `Validade` responde se a bolsa está vencida na data de referência)

### US-052 — Cenário Gherkin da Parte 2 executa com Cucumber

Como banca, quero ver o cenário Gherkin da Parte 2 rodando na esteira, para comprovar que o comportamento descrito é o que a API faz.

#### AC-163 — Cenário de estoque insuficiente roda com Cucumber

- **Dado** o arquivo `alocacao.feature` em `api/src/test/resources/features`, executado por Cucumber com `cucumber-spring` e o perfil de aceite do PostgreSQL
- **Quando** a operadora autenticada solicita com CSRF válido a alocação de 5 bolsas AB negativo e o hemocentro tem apenas 2 elegíveis
- **Então** a API responde 409 com `INSUFFICIENT_INVENTORY`, a requisição continua `PENDING`, as 2 bolsas continuam `AVAILABLE` e nenhuma alocação ou reserva é gravada

#### AC-164 — Cenário de alocação confirmada roda com Cucumber

- **Dado** o mesmo arquivo de cenários, com uma requisição pendente de 2 bolsas e 3 bolsas elegíveis
- **Quando** a operadora solicita a alocação
- **Então** a API responde 201, as 2 bolsas que vencem primeiro ficam `RESERVED` e a requisição fica `ALLOCATED`

### US-053 — Código organizado por bounded context e por camada

Como banca, quero encontrar um pacote por contexto com as três camadas dentro dele, para verificar a regra de dependência e as fronteiras entre contextos.

#### AC-165 — Cada classe está num contexto e numa camada, e o domínio é puro

- **Dado** o código de produção da API
- **Quando** o ArchUnit analisa os pacotes
- **Então** toda classe fica em `com.hemovia.api.<contexto>.<camada>` (ou na raiz da aplicação), os contextos são `estoque`, `requisicoes`, `expedicao`, `identidade`, `rede`, `doacao`, `estatisticas` e `compartilhado`, e `model.domain` não importa controller, repositório, JPA, Spring nem framework web

#### AC-166 — Contextos não acessam o repositório de outro contexto

- **Dado** o código de produção da API
- **Quando** o ArchUnit verifica as dependências entre contextos
- **Então** nenhuma classe de um contexto usa `repository.jpa` ou `repository.adapter` de outro contexto; Requisições aloca bolsas pela interface pública `ReservaDeBolsas` de Estoque

### US-054 — Evento de domínio entre contextos

Como squad, quero que Estoque publique a reserva confirmada e Requisições reaja a ela, para aproximar o monólito da projeção com microsserviços.

#### AC-167 — ReservaConfirmada publicada por Estoque atualiza a requisição em Requisições

- **Dado** uma requisição pendente com estoque suficiente
- **Quando** Estoque confirma a alocação e publica `ReservaConfirmada`
- **Então** o ouvinte de Requisições recebe o evento na mesma transação e a requisição fica `ALLOCATED`; o caso de uso de Estoque não altera o estado da requisição

### US-055 — Esteira publica a versão nova e confere que ela responde

Como squad, quero que a esteira publique a `main` depois dos testes e rode um teste de fumaça, para que a versão refatorada chegue à demo sem passo manual.

#### AC-168 — Push na main faz deploy após os testes e roda o teste de fumaça

- **Dado** o workflow `ci-cd.yml`
- **Quando** há push na `main`
- **Então** o deploy só roda depois dos jobs de teste e de imagem, reutiliza `deploy-aws-demo.yml` com a permissão OIDC, e um job de fumaça confere que `/readyz` responde 200 e que a API sem sessão responde 401; um teste vermelho impede o deploy

#### AC-169 — README documenta Arquitetura e Uso de IA

- **Dado** o README principal
- **Quando** a banca procura as seções exigidas
- **Então** encontra "Arquitetura" (contextos, camadas, onde está o agregado, como rodar os testes, link para `docs/arquitetura/` e a diferença em relação à árvore da Parte 2) e "Uso de IA" (ferramenta, finalidade e validação, conforme o PO-CESAR-021), além da URL da demo

## Fora de escopo

- Separar fisicamente os bancos ou extrair microsserviços; o monólito modular segue o ADR 0001 da Parte 2.
- Remover as associações JPA entre entidades de contextos diferentes; esta feature fecha o acesso entre contextos na camada de repositório e no caso de uso.
- Fazer o merge `develop → main` e acompanhar o deploy real; o squad faz isso pelo PR.
- Mudar o contrato HTTP público; os endpoints e os códigos de erro continuam iguais.

## Suposições

| ID | Suposição | Status | Resolução |
|---|---|---|---|
| ASM-021 | Mover todo o código para pacotes por contexto é aceito, desde que as specs anteriores tenham os caminhos atualizados e as provas regravadas. | confirmada | Usuário escolheu "Mover tudo por contexto" em 01/12/2026. |
| ASM-022 | A estrutura "contexto primeiro" (`<contexto>.<camada>`) atende melhor à rubrica do que a árvore "camada primeiro" da Parte 2; a diferença fica explicada no README. | confirmada | Diferença explicada no README; o usuário fez o merge do PR #89 (HemovIA/hemovia-backend) em 01/12/2026. |
| ASM-023 | O merge na `main` e o deploy real ficam com o squad. | confirmada | Usuário escolheu "Só preparar a esteira" em 01/12/2026. |

## Perguntas em aberto

| ID | Pergunta | Status | Resposta |
|---|---|---|---|
| Q-034 | Quanto do código reorganizar, como versionar e se fazer o deploy? | respondida | "Mover tudo por contexto"; "Use a onp-spec-driven para implementar as features, crie uma branch baseada na develop e na hora do PR o CI deve barrar caso dê algum erro."; "Só preparar a esteira". |

## Documentos relacionados

[PRD](prd.md) · [ADR](adr.md) · [TDD](design.md) · [Tarefas](tasks.md) · [Pesquisa](research.md)
