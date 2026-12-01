<!-- onp-spec:documentation-contract=v1 -->

# ADR: Pacote por contexto e agregado Alocação puro

> feature: ddd-parte3
> status: revisado

[PRD](prd.md) · [TDD](design.md) · [Spec](spec.md) · [Tarefas](tasks.md) · [Pesquisa](research.md)

## Identificação e contexto

Decisão do squad Hemovia em 01/12/2026, no domínio de arquitetura, atendendo AC-165, AC-166 e AC-158 a AC-162.

## Restrições e regras anteriores

Continuam valendo o ADR 0001 (`docs/arquitetura/adr/0001-decomposicao.md`, monólito modular) e o ADR 0002 (reserva integral em uma transação local). Também continuam as regras ArchUnit existentes de camada (controller sem persistência, service sem controller, DTO como record). A árvore da Parte 2 (camada primeiro, com subpacotes por contexto) é **substituída** pela organização "contexto primeiro", descrita abaixo.

## Alternativas consideradas

| Alternativa | Benefício | Custo / limitação |
|---|---|---|
| Camada primeiro (`controller/estoque`, ...), como na Parte 2 | Segue a árvore planejada | O contexto fica espalhado por cinco pacotes; a rubrica pede as três camadas "dentro de cada contexto" |
| **Contexto primeiro (`estoque/controller`, ...)** | Um pacote por contexto, com as camadas dentro dele; prepara a extração de serviço | Precisa ser explicado no README e muda os caminhos citados nas specs |
| Módulos Maven por contexto | Fronteira imposta pelo compilador | Inviável no prazo e muda a esteira e a imagem |
| Manter como está | Nenhum custo | Não atende o item A |

## Decisão e justificativa

Adotar `com.hemovia.api.<contexto>.<camada>`, com os contextos `estoque`, `requisicoes`, `expedicao`, `identidade`, `rede`, `doacao`, `estatisticas` e `compartilhado`. Dentro de cada contexto ficam `controller`, `dto`, `service`, `model` e `repository`, que mantêm as cinco camadas e as regras ArchUnit da Parte 1. O agregado `Alocacao` fica em `estoque.model.domain`, sem dependência de framework. Requisições chama Estoque pela interface `ReservaDeBolsas`. Estoque publica `ReservaConfirmada`, e Requisições a consome.

## Consequências e riscos

Ganhos: as fronteiras ficam visíveis e verificadas pelo ArchUnit, e o domínio fica testável sem Spring. Perdas: todos os imports mudam, e as specs anteriores precisam dos caminhos novos e de provas regravadas. As associações JPA entre contextos continuam, como dívida registrada no TDD (seção 6).

## Validade, revisão e substituição

Esta decisão deve ser revista se houver extração física de um contexto (ADR 0001) ou módulos Maven. Ela substitui só a árvore da Parte 2; os ADRs 0001 e 0002 continuam vigentes.

## Respostas e aprovação

Pergunta de 01/12/2026: "quanto do código do hemovia-backend eu reorganizo até as 19h15?". Resposta literal do usuário: "Mover tudo por contexto". Documentos afetados: README, `onpspec.config.json` e o campo `Arquivos:` das specs anteriores.
