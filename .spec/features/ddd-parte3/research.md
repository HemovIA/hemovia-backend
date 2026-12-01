<!-- onp-spec:documentation-contract=v1 -->

# Pesquisa de produto: DDD em código (Parte 3)

> feature: ddd-parte3
> status: revisado

[PRD](prd.md) · [ADR](adr.md) · [TDD](design.md) · [Spec](spec.md) · [Tarefas](tasks.md)

## Pergunta e hipótese

Pergunta: o que falta no código para atender a rubrica da Parte 3? Hipótese: as lacunas estão nos itens A a E; o domínio da alocação e os testes de aceite já existentes cobrem o comportamento.

## Concorrentes e alternativas

| Produto / alternativa | Comportamento observado | Fonte primária | Data da consulta | Limitações |
|---|---|---|---|---|
| Código atual (develop 8014b7c) | Pacotes só por camada; `Allocation` JPA anêmica; regras em `AllocateBloodRequest`; sem Cucumber; deploy só por `workflow_dispatch` | Repositório HemovIA/hemovia-backend | 01/12/2026 | Leitura de código; nenhuma execução nova antes desta feature |
| Fazer nada | Nota estimada entre 0,9 e 1,3 de 3,0 | Revisão de 01/12/2026 | 01/12/2026 | Estimativa qualitativa pela rubrica |
| Cucumber JVM com JUnit Platform | `cucumber-junit-platform-engine` + `@Suite` executa `.feature` no Surefire | cucumber.io/docs/installation/java | 01/12/2026 | Exige que o runner siga o padrão de nomes do Surefire |

## Evidências e dados

A evidência é a leitura do enunciado (3 páginas), do plano da Parte 2, do código, do `pom.xml` e dos workflows na revisão de 01/12/2026. Não há dados quantitativos de produto; a feature é de arquitetura.

## Viabilidade matemática e estatística

Não se aplica: a mudança não altera carga, latência nem volume. O custo é o tempo do squad até 19h15. O benefício esperado é a diferença entre a nota estimada e 3,0.

## Proposta e alternativas ao pedido

Implementar os itens A a E e o evento opcional, na branch `feat/ddd-parte3`, com o PR barrado pela CI. As alternativas de escopo do item A foram apresentadas ao usuário.

## Decisão e experimento

Decisão do usuário em 01/12/2026: "Mover tudo por contexto" e "Só preparar a esteira". A validação é a CI verde no PR e o `onp-spec audit --ci` com exit 0.
