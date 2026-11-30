# Histórias de usuário em BDD

Cenários em **Dado / Quando / Então** para as cinco disciplinas do Projeto Integrador. Os [diagramas por história](../diagramas/README.md) registram os fluxos do backlog. As [especificações](../.spec/features/) e [evidências de aceite](../.spec/verification/) detalham as funcionalidades implementadas.

## Programação Orientada a Objetos

### POOUS04 — Emissão de requisições hospitalares

Como profissional de um hospital, quero solicitar hemocomponentes para atender à demanda da minha unidade.

- **Dado** um profissional autorizado com vínculo a um hospital, **quando** ele envia uma requisição com quantidade positiva e prazo futuro, **então** a API retorna `201` e registra o pedido como `PENDING` para aquele hospital.
- **Dado** um profissional autorizado, **quando** ele informa quantidade zero, negativa ou ausente, **então** a API retorna `400` e a requisição não é gravada.

### POOUS06 — Alocação de bolsas compatíveis

Como operador do hemocentro, quero reservar bolsas compatíveis em ordem de validade para atender integralmente a um pedido.

- **Dado** um pedido pendente e estoque suficiente de hemácias compatíveis, **quando** o operador confirma a alocação, **então** a API retorna `201`, reserva as bolsas elegíveis que vencem primeiro e muda o pedido para `ALLOCATED`.
- **Dado** um pedido que excede o estoque elegível, **quando** o operador tenta alocá-lo, **então** a API retorna `409` com `INSUFFICIENT_INVENTORY` e o pedido continua pendente, sem reserva parcial.

[Arquivo de aceite da alocação](arquitetura/aceite/alocacao.feature)

### POOUS13 — Gestão do cadastro de hemocentros

Como administrador, quero manter o cadastro de hemocentros atualizado e preservar seus vínculos históricos.

- **Dado** um administrador e os dados válidos de localização, **quando** ele cadastra e atualiza um hemocentro, **então** a criação retorna `201` e a atualização retorna `200` com o mesmo ID.
- **Dado** um hemocentro com vínculos no sistema, **quando** o administrador o exclui, **então** a API retorna `204`, o centro sai das consultas de ativos e os vínculos históricos permanecem.

[História POOUS13](https://github.com/HemovIA/hemovia-backend/issues/64)

## Algoritmos e Estruturas de Dados

### AEDUS02 — Lista de bolsas no estoque

Como operador do estoque, quero inserir e localizar bolsas pela identificação para gerenciar o inventário.

- **Dado que** existe uma lista de estoque e uma bolsa válida recém-chegada, **quando** o operador insere a bolsa e busca seu identificador, **então** encontra a bolsa cadastrada pela busca linear.
- **Dado que** a lista contém bolsas, **quando** o operador tenta remover um identificador ausente, **então** a operação sinaliza que a bolsa não foi encontrada e preserva as demais entradas.

[Exercício de AED da Unidade 1](../aed-u1/README.md)

### AEDUS04 — Caminho mínimo na malha cadastrada

Como operador de logística, quero calcular a rota de menor tempo entre um hemocentro e um hospital para planejar a entrega.

- **Dado que** existe uma malha direcionada cadastrada com mais de um caminho entre a origem e o destino, **quando** o operador solicita a prévia da rota com prazo compatível, **então** o cálculo escolhe o caminho de menor duração na malha.
- **Dado** um caminho cuja duração ultrapassa a janela de entrega, **quando** o operador solicita a prévia, **então** a API rejeita a rota para aquele prazo e não reserva estoque.

[Diagrama AEDUS04](../diagramas/README.md#aedus04) · [Especificação de roteirização](../.spec/features/aedus04-poous07-roteirizacao/)

## Estatística e Probabilidade

### ESTUS01 — Análise descritiva do estoque

Como operador da rede, quero consultar o estoque por tipo sanguíneo e componente para entender a distribuição das bolsas.

- **Dado** estoque registrado e uma sessão com papel `ADMIN` ou `HEMOCENTRO`, **quando** o operador consulta as estatísticas de estoque, **então** a API retorna os indicadores agrupados por tipo sanguíneo e componente.
- **Dado que** existe uma sessão com papel `HOSPITAL`, **quando** o usuário solicita essas estatísticas de toda a rede, **então** a API retorna `403`.

[Diagrama ESTUS01](../diagramas/README.md#estus01) · [Especificação de estatísticas](../.spec/features/estus01-estus02-estatisticas/)

## Infraestrutura de Software

### SOUS02 — Publicação da demonstração

Como mantenedor, quero publicar uma versão validada do frontend e da API para disponibilizar a demonstração.

- **Dado** commits na `main` dos dois repositórios com CI aprovada, **quando** o mantenedor dispara a publicação e a nova versão passa nas verificações de prontidão e da SPA, **então** a VM registra a versão com o par de commits.
- **Dado** que um dos commits ainda não tem CI aprovada, **quando** o mantenedor dispara o workflow, **então** a preparação falha antes da aplicação da versão na VM.

[Diagrama do deploy atual](arquitetura/diagramas/deploy-atual.md) · [Workflow de publicação](../.github/workflows/deploy-aws-demo.yml)

## Infraestrutura de Comunicação

### Observabilidade da API e da infraestrutura

Como avaliador, quero consultar métricas, logs e traces para verificar o comportamento da aplicação durante a demonstração.

- **Dado que** a stack foi provisionada e houve uma requisição de sangue processada, **quando** o avaliador filtra os logs da API no Loki e abre o `traceId`, **então** o Grafana mostra o trace correspondente no Tempo com os spans da requisição.
- **Dado** um visitante sem sessão no Grafana da demo, **quando** ele abre a URL da avaliação, **então** o Grafana apresenta a tela de login. A conta Viewer dá acesso de leitura aos dashboards.

[Relatório e evidências](observabilidade/relatorio.pdf) · [Especificação de observabilidade](../.spec/features/observabilidade/)
