<!-- onp-spec:documentation-contract=v1 -->

# PRD: DDD em código (Trabalho U2 · Parte 3)

> feature: ddd-parte3
> status: revisado

[ADR](adr.md) · [TDD](design.md) · [Spec](spec.md) · [Tarefas](tasks.md) · [Pesquisa](research.md)

## Pedido original do cliente

> Use a onp-spec-driven para implementar as features, crie uma branch baseada na develop e na hora do PR o CI deve barrar caso dê algum erro.

Pedido anterior, na sessão de revisão de 01/12/2026: "Eu quero implementar o exigido do professor para atingir a nota máxima." Fonte do requisito: enunciado "Trabalho U2 - Parte 3 - Entrega Final DDD em Código - 2026.2" (CESAR School, entrega em 01/12/2026, 19h15).

## Problema, público e contexto

O planejamento da Parte 2 (`docs/arquitetura/README.md`) definiu contextos, o agregado Alocação e o cenário Gherkin AC-031, mas o código continuava organizado só por camada. A alocação era uma entidade JPA anêmica, e as regras ficavam no caso de uso. O Cucumber não rodava, e o deploy dependia de um disparo manual. O público é o squad e a banca da disciplina.

## Resultados desejados e métricas

A meta é chegar ao nível "Excelente" nos cinco itens da rubrica (A 0,7; B 0,7; C 0,8; D 0,4; E 0,4). A linha de base da revisão de 01/12 ficava entre 0,9 e 1,3 de 3,0. A evidência é o ArchUnit verde, os testes unitários e o Cucumber passando na CI, o ciclo vermelho → verde → refatoração no histórico e o workflow de deploy com teste de fumaça.

## Requisitos e prioridades

| Requisito | Palavras do cliente / origem | Prioridade | Critérios na spec |
|---|---|---|---|
| Agregado e objetos de valor puros | Enunciado, item B | Alta | AC-158, AC-159, AC-160, AC-161, AC-162 |
| Cucumber e TDD na esteira | Enunciado, item C | Alta | AC-163, AC-164 |
| Pacote por contexto, três camadas, sem acesso entre contextos | Enunciado, item A; "Mover tudo por contexto" | Alta | AC-165, AC-166 |
| Evento entre contextos | Enunciado, opcional | Média | AC-167 |
| Deploy pela esteira e teste de fumaça | Enunciado, item D; "Só preparar a esteira" | Alta | AC-168 |
| README com Arquitetura e Uso de IA | Enunciado, item E | Alta | AC-169 |

## Escopo e exclusões

Estão no escopo a branch `feat/ddd-parte3` a partir da `develop`, o PR com a CI barrando erros e a atualização dos caminhos nas specs anteriores. Ficam de fora o merge na `main`, o deploy real e a separação física de bancos.

## Regras de produto e domínios

As regras vêm da POOUS06 (AC-030 a AC-035) e não mudam: FEFO, reserva integral, 409 `INSUFFICIENT_INVENTORY` e `REQUEST_ALREADY_PROCESSED`. ADR 0001 (monólito modular) e ADR 0002 (reserva integral em uma transação local) continuam valendo. Os domínios afetados são estoque, requisições e a arquitetura de todos os contextos.

## Dependências, riscos e suposições

Dependências: Cucumber 7 (Maven Central), JDK 21 na CI e o workflow `deploy-aws-demo.yml`. O principal risco é que a mudança de pacotes deixe desatualizadas as provas de 18 features (ASM-001). O prazo também é curto.

## Validação com o cliente

Perguntas feitas em 01/12/2026 pela ferramenta de perguntas. Respostas literais: "Mover tudo por contexto"; "Use a onp-spec-driven para implementar as features, crie uma branch baseada na develop e na hora do PR o CI deve barrar caso dê algum erro."; "Só preparar a esteira".
