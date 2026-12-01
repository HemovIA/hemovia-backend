<!-- onp-spec:documentation-contract=v1 -->

# TDD: DDD em código (Parte 3)

> feature: ddd-parte3
> status: revisado

[PRD](prd.md) · [ADR](adr.md) · [Spec](spec.md) · [Tarefas](tasks.md) · [Pesquisa](research.md)

## 1. Identificação e responsáveis

Autor: squad Hemovia, com apoio do Claude Code. Responsável técnico: Vinicius Wagner. Data: 01/12/2026. Versão 1. A revisão é feita pelo squad no PR da branch `feat/ddd-parte3`.

## 2. Contexto e sistema atual

A API Spring Boot (Java 21) organizava o código só por camada: `controller`, `dto`, `service`, `model` e `repository`. O fluxo de alocação (`POST /api/v1/requests/{id}/allocate`) bloqueava a requisição e as bolsas, filtrava por compatibilidade, aplicava `FefoQueue`, gravava `Allocation`, `AllocationItem` e `StockMovement` e calculava a rota, tudo em `AllocateBloodRequest` (contexto Requisições). Esse caso de uso acessava as bolsas de Estoque por `RequestAllocationStore`. Documentos anteriores: `docs/arquitetura/README.md`, ADR 0001 e 0002 e a spec `poous06-poous12`.

## 3. Problema e motivação

A rubrica da Parte 3 exige contextos visíveis, um agregado com invariantes, Cucumber, TDD e deploy pela esteira. Sem a mudança, a nota estimada fica entre 0,9 e 1,3 de 3,0 (PRD).

## 4. Escopo e não objetivos

Entregas: AC-158 a AC-169. Não objetivos: microsserviços, bancos separados, remover associações JPA entre contextos, mudar o contrato HTTP e fazer o deploy real.

## 5. Solução e arquitetura

**Pacotes.** `com.hemovia.api.<contexto>.<camada>`. A camada mantém os nomes `controller`, `dto`, `service`, `model` e `repository`, com seus subpacotes atuais. Mapeamento:

| Contexto | Conteúdo principal |
|---|---|
| `estoque` | Bolsas, doações (entrada), movimentos de estoque, alocação, reserva, FEFO, compatibilidade |
| `requisicoes` | Requisições hospitalares, emissão, consulta, cancelamento, fila de prioridade |
| `expedicao` | Grafo viário, rotas, Dijkstra, transporte, viagens, veículos, telemetria, provedor OSRM |
| `identidade` | Login, sessão, tokens, usuários, papéis, vínculo |
| `rede` | Hospitais e hemocentros (instituições da rede) |
| `doacao` | Doadores e o chat de doação |
| `estatisticas` | Indicadores de demanda e estoque |
| `compartilhado` | Configuração web, tratamento de erros, segurança HTTP, tipos sanguíneos, relógio, usuário atual, paginação, objetos de valor comuns |

**Domínio.** `estoque.model.domain` contém `Alocacao` (raiz), `ItemDeReserva`, `BolsaCandidata`, `QuantidadeSolicitada`, `CriteriosDeSelecao`, `TipoSanguineo`, `Validade`, `EstoqueInsuficienteException` e `AlocacaoInvalidaException`. `Alocacao.confirmar(List<BolsaCandidata>)` filtra as bolsas elegíveis (mesmo hemocentro, disponível, compatível, não vencida na data de referência), rejeita IDs repetidos, ordena por validade (FEFO, desempate por ID) e só cria os itens se houver a quantidade exata. Caso contrário, lança exceção e não muda o estado.

**Contrato entre contextos.** `estoque.model.contrato.ReservaDeBolsas` (interface pública, contrato publicado do contexto) com `reservar(PedidoDeReserva)`, implementada em Estoque pelo caso de uso `ConfirmarReservaDeBolsas`. O caso de uso monta o agregado, converte as entidades JPA em `BolsaCandidata`, persiste com o adaptador e publica `ReservaConfirmada` (`estoque.model.domain.evento`) pelo `ApplicationEventPublisher`. Cada contexto publica contratos em `<contexto>.model.contrato` (`RedeDeAtendimento`, `CadastroDePessoas`, `ConsultaDeReservas`, `ConsultaDeRequisicoes`, `ConsultaDeTransportes`, `ConsultaDeUsuarios`), implementados pelo adaptador do próprio contexto; assim os outros contextos não usam repositórios alheios e as regras de camada da Parte 1 continuam válidas. A Expedição registra a rota da alocação por `RegisterAllocationRoute`. `requisicoes.service.usecase.AllocateBloodRequest` bloqueia a requisição, valida o estado, chama `ReservaDeBolsas` e calcula a rota por `expedicao`. `requisicoes.service.ReservaConfirmadaListener` (`@EventListener`, mesma transação) marca a requisição como `ALLOCATED`.

**Falhas.** `EstoqueInsuficienteException` é traduzida para a `InsufficientInventoryException` existente (409 `INSUFFICIENT_INVENTORY`). Qualquer exceção desfaz a transação, como no ADR 0002.

## 6. Riscos e mitigação

| Risco | Evidência / hipótese | Probabilidade | Impacto | Mitigação | Responsável |
|---|---|---|---|---|---|
| Quebra de compilação ou de membros package-private ao mover pacotes | Muitas classes no mesmo pacote | Alta | Alto | Script de movimentação com imports explícitos e compilação completa | Squad |
| Provas desatualizadas nas 18 features | `Arquivos:` cita caminhos antigos | Certa | Alto | Reescrever caminhos por mapa e regravar provas com `test-formularios.ps1 -Verify` | Squad |
| Associações JPA entre contextos | `BloodRequest` → `Hospital`, `Allocation` → `BloodRequest` | Certa | Médio | Dívida registrada; ArchUnit fecha repositórios e adaptadores | Squad |
| Cucumber fora do Surefire | Perfil inclui só `*Test`/`*IT` | Média | Alto | Runner `AlocacaoCucumberTest` | Squad |

## 7. Plano de implementação

Sequência: spec (este commit); testes vermelhos do domínio (T-073); domínio verde (T-074); refatoração com integração no caso de uso e evento (T-075); mover pacotes e ArchUnit (T-076); Cucumber (T-077); esteira (T-078); README (T-079); caminhos e provas (T-080). Não há paralelismo, porque a mudança de pacotes toca todos os arquivos.

## 8. Segurança e privacidade

Autenticação, CSRF e papéis não mudam (`SecurityConfig` só troca de pacote). O teste de fumaça só faz GET sem credenciais. O deploy continua usando OIDC sem segredos no repositório. Os dados são sintéticos.

## 9. Estratégia de testes

AC-158 a AC-162: JUnit puro em `estoque.model.domain`. AC-163 e AC-164: Cucumber com MockMvc e PostgreSQL. AC-165 e AC-166: ArchUnit. AC-167: teste de aceite da alocação, conferindo o estado gravado pelo ouvinte. AC-168 e AC-169: testes que leem o workflow e o README. Regressão: a suíte Maven completa e as provas das features anteriores.

## 10. Operação e observabilidade

As métricas, logs e o `/readyz` não mudam. O job `smoke` registra o código HTTP de `/readyz` e da API sem sessão.

## 11. Reversão e recuperação

Gatilho: CI vermelha ou smoke falhando depois do merge. Reversão: o workflow `rollback.yml` existente, ou um revert do merge. Não há migração de dados.

## 12. Métricas de sucesso

Os cinco itens da rubrica em "Excelente", a CI verde no PR e o `audit --ci` com exit 0.

## 13. Glossário e domínios

Os termos são os do glossário da Parte 2. No código, o domínio novo usa português (Alocação, Bolsa, Reserva). As classes existentes continuam em inglês, e a diferença fica explicada no README.

## 14. Alternativas e decisões

Ver o [ADR](adr.md): contexto primeiro, em vez de camada primeiro ou de módulos Maven.

## 15. Dependências e compatibilidade

Cucumber 7.x (`cucumber-java`, `cucumber-spring`, `cucumber-junit-platform-engine`) e `junit-platform-suite`, com versões do BOM do Spring Boot. O workflow de deploy precisa de `id-token: write` e das variáveis AWS já configuradas.

## 16. Performance e capacidade

Não se aplica: a seleção continua O(n log n) sobre as bolsas bloqueadas, como antes.

## 17. Migração e implantação

Não há migração de schema. A implantação acontece pelo merge na `main`, com deploy e smoke automáticos.

## 18. Perguntas e suposições

ASM-021, ASM-022 e ASM-023 e Q-034 estão na [spec](spec.md).

## 19. Marcos e acompanhamento

Marco único: PR pronto antes de 19h15 de 01/12/2026. O acompanhamento é feito pela lista de tarefas do harness.

## 20. Revisão e rastreabilidade

PRD → ADR → este TDD → spec (US-050 a US-055, AC-158 a AC-169) → tarefas T-073 a T-080 → testes anotados no manifesto `scripts/spec-java/acceptance-cases.json`.

Estrutura baseada no [Technical Design Doc Creator, Tech Leads Club](https://github.com/tech-leads-club/agent-skills/blob/main/packages/skills-catalog/skills/%28creation%29/create-technical-design-doc/SKILL.md); texto e requisitos de rastreabilidade adaptados para este projeto.
