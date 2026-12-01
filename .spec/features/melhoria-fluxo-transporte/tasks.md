# Tarefas da melhoria do fluxo de transporte

> feature: melhoria-fluxo-transporte

Os caminhos registram os arquivos da implementação. Cada tarefa exige prova dos critérios para ser concluída.

## T-065 — Usar os cadastros no cálculo de destino único [concluida]
- Refs: US-045, AC-140, AC-141, AC-142
- Arquivos: api/src/main/java/com/hemovia/api/expedicao/service/usecase/CalculateDeliveryRoute.java, api/src/main/java/com/hemovia/api/expedicao/service/port/output/RoadRoutingProvider.java, api/src/test/java/com/hemovia/api/controller/TripAcceptanceTest.java, api/src/test/java/com/hemovia/api/controller/DeliveryRouteAcceptanceTest.java, api/src/test/java/com/hemovia/api/expedicao/service/usecase/StopSequenceOptimizerTest.java
- Modelo: gpt-6.2-sol
- Esforço: medio
- Notas: Cobrir prévia e alocação sem malha em integração com provedor simulado. Conferir o tratamento de coordenadas ausentes, falha do provedor e ausência de caminho.

## T-066 — Listar e validar alocações aptas à expedição [concluida]
- Refs: US-046, AC-143, AC-145
- Arquivos: api/src/main/java/com/hemovia/api/expedicao/controller/TripPlanningController.java, api/src/main/java/com/hemovia/api/expedicao/dto/internal/TripPlan.java, api/src/main/java/com/hemovia/api/estoque/repository/jpa/AllocationRepository.java, api/src/main/java/com/hemovia/api/identidade/repository/jpa/SpringDataUserRepository.java, api/src/main/java/com/hemovia/api/expedicao/service/usecase/ListDispatchCandidates.java, api/src/test/java/com/hemovia/api/controller/TripAcceptanceTest.java
- Modelo: gpt-6.2-sol
- Esforço: medio
- Notas: Restringir por hemocentro, estado da requisição, disponibilidade da alocação e reserva das bolsas. Reutilizar esta validação na prévia e na saída. Testar isolamento e seleção obsoleta.

## T-067 — Ordenar paradas por prazo, prioridade e trajeto [concluida]
- Refs: US-047, AC-146, AC-147, AC-148, AC-149
- Arquivos: api/src/main/java/com/hemovia/api/expedicao/dto/request/TripPlanRequest.java, api/src/main/java/com/hemovia/api/expedicao/service/port/output/RoadRoutingProvider.java, api/src/main/java/com/hemovia/api/expedicao/service/routing/OsrmRoadRoutingProvider.java, api/src/main/java/com/hemovia/api/expedicao/service/usecase/PreviewTrip.java, api/src/main/java/com/hemovia/api/expedicao/service/usecase/StopSequenceOptimizer.java, api/src/test/java/com/hemovia/api/controller/TripAcceptanceTest.java, api/src/test/java/com/hemovia/api/expedicao/service/usecase/StopSequenceOptimizerTest.java
- Modelo: gpt-6.2-sol
- Esforço: alto
- Notas: Implementar após T-065 e T-066. Testar com relógio fixo e matriz direcional, incluindo tempo de atendimento, rota inviável e retorno opcional.

## T-068 — Registrar a viagem e tornar a saída atômica [concluida]
- Refs: US-048, AC-150, AC-151, AC-152
- Arquivos: api/src/main/java/com/hemovia/api/expedicao/controller/TripController.java, api/src/main/java/com/hemovia/api/expedicao/dto/request/StartTripRequest.java, api/src/main/java/com/hemovia/api/expedicao/dto/response/TripResponse.java, api/src/main/java/com/hemovia/api/expedicao/repository/adapter/TripStore.java, api/src/main/java/com/hemovia/api/expedicao/repository/adapter/TransportLifecycleStoreAdapter.java, api/src/main/java/com/hemovia/api/expedicao/service/usecase/StartTrip.java, api/src/main/resources/db/migration/V20__create_trips_and_stops.sql, api/src/test/java/com/hemovia/api/controller/TripAcceptanceTest.java
- Modelo: gpt-6.2-sol
- Esforço: alto
- Notas: Implementar após T-067. Testar em PostgreSQL o conflito de veículo, a disputa por alocação, a atomicidade e a leitura de transportes históricos. Revalidar prazos e elegibilidade antes da saída.

## T-069 — Autorizar o roteiro do motorista e confirmar paradas [concluida]
- Refs: US-049, AC-153, AC-154, AC-155, AC-156, AC-157
- Arquivos: api/src/main/java/com/hemovia/api/identidade/controller/security/SecurityConfig.java, api/src/main/java/com/hemovia/api/rede/dto/request/HospitalRequest.java, api/src/main/java/com/hemovia/api/rede/dto/response/HospitalResponse.java, api/src/main/java/com/hemovia/api/rede/model/entity/Hospital.java, api/src/main/java/com/hemovia/api/rede/service/usecase/CreateHospital.java, api/src/main/java/com/hemovia/api/rede/service/usecase/QueryHospitals.java, api/src/main/java/com/hemovia/api/expedicao/service/usecase/QueryTrips.java, api/src/main/java/com/hemovia/api/expedicao/service/usecase/CompleteTripStop.java, api/src/test/java/com/hemovia/api/controller/TripAcceptanceTest.java
- Modelo: gpt-6.2-sol
- Esforço: alto
- Notas: Implementar após T-068. Provar confirmação idempotente, transições por parada, conclusão da viagem e isolamento por motorista, hospital e hemocentro.

## T-070 — Entregar o planejamento da expedição no frontend [concluida]
- Refs: US-046, US-047, AC-143, AC-144, AC-145, AC-148, AC-149
- Arquivos: ../hemovia-frontend/src/App.tsx, ../hemovia-frontend/src/pages.tsx, ../hemovia-frontend/src/transport-planner.tsx, ../hemovia-frontend/src/trips.ts, ../hemovia-frontend/src/demo.ts, ../hemovia-frontend/src/styles.css, ../hemovia-frontend/tests/donor.spec.ts, ../hemovia-frontend/tests/transport-trip-integrated.spec.ts
- Modelo: gpt-6.2-sol
- Esforço: medio
- Notas: Implementar após T-068, com os contratos de seleção, prévia e saída disponíveis. Cobrir seleção por hospital, subconjunto de requisições, roteiro inviável e retorno.

## T-071 — Entregar o roteiro do motorista no celular [concluida]
- Refs: US-049, AC-153, AC-154, AC-155, AC-157
- Arquivos: ../hemovia-frontend/src/App.tsx, ../hemovia-frontend/src/driver-itinerary.tsx, ../hemovia-frontend/src/registries.tsx, ../hemovia-frontend/src/styles.css, ../hemovia-frontend/src/trips.ts, ../hemovia-frontend/tests/transport-trip-integrated.spec.ts
- Modelo: gpt-6.2-sol
- Esforço: medio
- Notas: Implementar após T-069 e T-070. Provar login da conta vinculada, próxima parada, abertura da navegação, conferência da carga e confirmação. Conferir apresentação móvel.

## T-072 — Integrar as provas e atualizar o roteiro operacional [em-andamento]
- Refs: US-045, US-048, US-049, AC-140, AC-150, AC-152, AC-154
- Arquivos: scripts/spec-java/acceptance-cases.json, scripts/spec-java/verify-tests.mjs, scripts/spec-java/test-formularios.ps1, onpspec.config.json, README.md, api/src/test/java/com/hemovia/api/ApiApplicationTests.java, api/src/test/java/com/hemovia/api/model/MigrationSourcesTest.java, api/src/test/java/com/hemovia/api/migration/AtualizacaoDeBancoLegadoTest.java, api/src/test/java/com/hemovia/api/migration/MigracoesEmBancoVazioTest.java, api/src/test/java/com/hemovia/api/migration/MigracaoV16TransportesTest.java, api/src/test/java/com/hemovia/api/documentation/OpenApiContractIT.java, ../hemovia-frontend/docs/roteiros-demo/04-requisicoes-e-distribuicao.md, ../hemovia-frontend/tests/transport-trip-integrated.spec.ts
- Modelo: gpt-6.2-sol
- Esforço: medio
- Notas: A verificação registrou 18 critérios aprovados. A suíte executou 510 testes Java e 26 cenários Playwright com sucesso. A auditoria global acusou 17 provas desatualizadas de outras features e nenhum achado nesta feature.

