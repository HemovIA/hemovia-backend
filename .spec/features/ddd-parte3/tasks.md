<!-- onp-spec:documentation-contract=v1 -->

# Tasks: DDD em código (Parte 3)

> feature: ddd-parte3

## T-073 — Escrever os testes do agregado Alocação e dos objetos de valor (vermelho) [concluida]

- Refs: US-050, US-051, AC-158, AC-159, AC-160, AC-161, AC-162
- Arquivos: api/src/test/java/com/hemovia/api/estoque/model/domain/AlocacaoTest.java, api/src/test/java/com/hemovia/api/estoque/model/domain/ObjetosDeValorTest.java
- Notas: Commit separado, com a CI vermelha de propósito: prova do ciclo TDD e de que a esteira barra teste vermelho.

## T-074 — Implementar o agregado Alocação e os objetos de valor (verde) [concluida]

- Refs: US-050, US-051, AC-158, AC-159, AC-160, AC-161, AC-162
- Arquivos: api/src/main/java/com/hemovia/api/estoque/model/domain/Alocacao.java, api/src/main/java/com/hemovia/api/estoque/model/domain/ItemDeReserva.java, api/src/main/java/com/hemovia/api/estoque/model/domain/BolsaCandidata.java, api/src/main/java/com/hemovia/api/estoque/model/domain/QuantidadeSolicitada.java, api/src/main/java/com/hemovia/api/estoque/model/domain/CriteriosDeSelecao.java, api/src/main/java/com/hemovia/api/estoque/model/domain/TipoSanguineo.java, api/src/main/java/com/hemovia/api/estoque/model/domain/Validade.java, api/src/main/java/com/hemovia/api/estoque/model/domain/EstoqueInsuficienteException.java, api/src/main/java/com/hemovia/api/estoque/model/domain/AlocacaoInvalidaException.java
- Notas: Java puro, sem Spring, JPA nem banco.

## T-075 — Usar o agregado na alocação e publicar ReservaConfirmada (refatoração) [concluida]

- Refs: US-050, US-053, US-054, AC-166, AC-167
- Arquivos: api/src/main/java/com/hemovia/api/estoque/model/contrato/ReservaDeBolsas.java, api/src/main/java/com/hemovia/api/estoque/model/contrato/PedidoDeReserva.java, api/src/main/java/com/hemovia/api/estoque/model/contrato/ConsultaDeReservas.java, api/src/main/java/com/hemovia/api/estoque/repository/adapter/ConsultaDeReservasAdapter.java, api/src/main/java/com/hemovia/api/estoque/service/usecase/ConfirmarReservaDeBolsas.java, api/src/main/java/com/hemovia/api/estoque/model/domain/evento/ReservaConfirmada.java, api/src/main/java/com/hemovia/api/estoque/repository/port/RequestAllocationStore.java, api/src/main/java/com/hemovia/api/estoque/repository/adapter/RequestAllocationStoreAdapter.java, api/src/main/java/com/hemovia/api/requisicoes/service/ReservaConfirmadaListener.java, api/src/main/java/com/hemovia/api/requisicoes/service/usecase/AllocateBloodRequest.java, api/src/main/java/com/hemovia/api/requisicoes/model/contrato/ConsultaDeRequisicoes.java, api/src/main/java/com/hemovia/api/requisicoes/repository/adapter/ConsultaDeRequisicoesAdapter.java, api/src/main/java/com/hemovia/api/rede/model/contrato/RedeDeAtendimento.java, api/src/main/java/com/hemovia/api/rede/repository/adapter/RedeDeAtendimentoAdapter.java, api/src/main/java/com/hemovia/api/doacao/model/contrato/CadastroDePessoas.java, api/src/main/java/com/hemovia/api/doacao/repository/adapter/CadastroDePessoasAdapter.java, api/src/main/java/com/hemovia/api/expedicao/model/contrato/ConsultaDeTransportes.java, api/src/main/java/com/hemovia/api/expedicao/repository/adapter/ConsultaDeTransportesAdapter.java, api/src/main/java/com/hemovia/api/expedicao/repository/port/DeliveryRouteStore.java, api/src/main/java/com/hemovia/api/expedicao/repository/adapter/DeliveryRouteStoreAdapter.java, api/src/main/java/com/hemovia/api/expedicao/service/usecase/RegisterAllocationRoute.java, api/src/main/java/com/hemovia/api/identidade/model/contrato/ConsultaDeUsuarios.java, api/src/main/java/com/hemovia/api/identidade/repository/adapter/ConsultaDeUsuariosAdapter.java, api/src/test/java/com/hemovia/api/estoque/service/usecase/ReservaConfirmadaEventoTest.java
- Notas: O caso de uso de Requisições deixa de acessar as bolsas e chama a interface pública de Estoque. O contrato HTTP não muda.

## T-076 — Mover o código para pacotes por contexto e reforçar o ArchUnit [concluida]

- Refs: US-053, AC-165, AC-166
- Arquivos: api/src/main/java/com/hemovia/api, api/src/test/java/com/hemovia/api/architecture/ArquiteturaTest.java, api/src/test/java/com/hemovia/api/architecture/RegrasDeArquitetura.java, api/src/test/java/com/hemovia/api/architecture/ContextosTest.java, api/src/main/resources/application.yaml, scripts/spec-java/mover-por-contexto.mjs, scripts/spec-java/mapa-contextos.json
- Notas: Script de movimentação com mapa explícito de classe para contexto. Os testes continuam nos pacotes atuais, só com os imports atualizados.

## T-077 — Executar o cenário Gherkin com Cucumber [concluida]

- Refs: US-052, AC-163, AC-164
- Arquivos: api/pom.xml, api/src/test/resources/features/alocacao.feature, api/src/test/java/com/hemovia/api/bdd/AlocacaoCucumberTest.java, api/src/test/java/com/hemovia/api/bdd/AlocacaoSteps.java, api/src/test/java/com/hemovia/api/bdd/CucumberSpringConfiguration.java
- Notas: O runner termina em Test para entrar no perfil de aceite e na CI.

## T-078 — Deploy automático na main e teste de fumaça [concluida]

- Refs: US-055, AC-168
- Arquivos: .github/workflows/ci-cd.yml, .github/workflows/deploy-aws-demo.yml, api/src/test/java/com/hemovia/api/architecture/EsteiraTest.java
- Notas: O deploy reutiliza deploy-aws-demo.yml e só roda após test e image.

## T-079 — README com Arquitetura e Uso de IA [concluida]

- Refs: US-055, AC-169
- Arquivos: README.md, api/src/test/java/com/hemovia/api/architecture/EsteiraTest.java

## T-080 — Atualizar caminhos nas specs anteriores e regravar provas [concluida]

- Refs: US-053, AC-165
- Arquivos: onpspec.config.json, scripts/spec-java/acceptance-cases.json, scripts/spec-java/atualizar-caminhos-specs.mjs
- Notas: Reescrita mecânica pelo mapa de movimentação; depois `test-formularios.ps1 -Verify -All` e `audit --ci`.

## Documentos relacionados

[PRD](prd.md) · [ADR](adr.md) · [TDD](design.md) · [Spec](spec.md) · [Pesquisa](research.md)
