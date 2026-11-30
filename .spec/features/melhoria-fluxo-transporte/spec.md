# Melhoria do fluxo de transporte

> feature: melhoria-fluxo-transporte
> status: em-implementacao

## Contexto

A expedição cadastra pontos e ligações na malha mesmo quando o Hemovia já conhece as coordenadas dos estabelecimentos. O transporte atual atende uma alocação por saída. A melhoria usa as coordenadas do cadastro e reúne requisições de vários hospitais em um único roteiro executável pelo motorista.

## Histórias

### US-045 — Calcular pelo cadastro

Como profissional do hemocentro, quero calcular o trajeto usando a localização já cadastrada, para começar a enviar a um hospital sem preparar a malha manualmente.

#### AC-140 — Hospital cadastrado já é roteável

- **Dado** um hemocentro e um hospital com coordenadas válidas e sem pontos ou ligações na malha
- **Quando** a expedição calcula a rota de um destino e aloca uma requisição elegível
- **Então** o Hemovia usa as coordenadas de cadastro, fornece tempo, distância e trajeto e vincula à alocação a rota necessária para expedir.

#### AC-141 — Localização pendente aparece no planejamento

- **Dado** um destino sem coordenadas válidas
- **Quando** a expedição tenta planejar a entrega
- **Então** o Hemovia identifica o estabelecimento com problema e orienta corrigir o cadastro, sem emitir uma rota calculada.

#### AC-142 — Falha do roteamento permite nova tentativa

- **Dado** um provedor temporariamente indisponível ou um trecho sem caminho por rua
- **Quando** a expedição calcula a rota
- **Então** o Hemovia informa o motivo, mantém a seleção e não altera a reserva das bolsas. Após uma falha temporária, a expedição pode tentar de novo.

### US-046 — Montar a carga

Como profissional da expedição, quero selecionar requisições agrupadas por hospital, para montar a carga com as bolsas já reservadas.

#### AC-143 — A expedição vê as requisições elegíveis

- **Dado** requisições com estados e hemocentros diferentes
- **Quando** a expedição abre o planejamento
- **Então** a tela lista somente as requisições com alocação ativa do seu hemocentro e livres para expedir, agrupadas por hospital, com prazo, prioridade e quantidade de bolsas.

#### AC-144 — A seleção define as paradas e a carga

- **Dado** dois hospitais com requisições elegíveis, um deles com múltiplas requisições
- **Quando** a expedição seleciona um hospital inteiro e marca apenas uma requisição do outro
- **Então** a prévia contém uma parada por hospital e exatamente as bolsas das requisições escolhidas.

#### AC-145 — Seleção desatualizada é sinalizada

- **Dado** uma requisição que se torna indisponível depois de selecionada
- **Quando** a expedição calcula ou confirma a viagem
- **Então** o Hemovia identifica a requisição afetada, mantém a seleção para revisão e não expede nenhuma das bolsas.

### US-047 — Calcular a sequência de paradas

Como profissional da expedição, quero revisar a melhor sequência calculada pelo Hemovia, para atender os prazos e reduzir o tempo de viagem.

#### AC-146 — Prazos limitam a ordem das entregas

- **Dado** duas sequências em que a mais curta perde um prazo e a outra cumpre todos os prazos incluindo o tempo de atendimento
- **Quando** a expedição calcula a rota
- **Então** a prévia escolhe a sequência viável e mostra as chegadas previstas, a duração e a distância.

#### AC-147 — Prioridade e tempo decidem entre sequências viáveis

- **Dado** sequências viáveis com diferença nos horários das requisições críticas, e outro cenário em que o atendimento por prioridade é equivalente
- **Quando** a expedição calcula as rotas
- **Então** no primeiro cenário, a prévia antecipa as entregas críticas e, no segundo, escolhe a sequência de menor duração.

#### AC-148 — Rota inviável explica o conflito

- **Dado** uma seleção que perde ao menos um prazo em qualquer sequência
- **Quando** a expedição calcula a rota
- **Então** a tela identifica as requisições afetadas e as previsões que excedem o prazo, impede a expedição desse plano e permite ajustar a seleção e recalcular.

#### AC-149 — Retorno é uma escolha por viagem

- **Dado** uma rota com paradas e estimativas de ida conhecidas
- **Quando** a expedição aciona ou desativa a opção de retorno ao hemocentro
- **Então** o resumo inclui o último trecho de volta, sua duração e distância somente quando a opção está ligada. O retorno não aparece como entrega.

### US-048 — Despachar uma viagem

Como profissional da expedição, quero confirmar uma viagem com um veículo e um motorista, para despachar as bolsas de várias requisições de uma só vez.

#### AC-150 — Uma saída despacha todas as paradas

- **Dado** uma prévia viável com motorista e veículo elegíveis
- **Quando** a expedição confirma a saída
- **Então** uma viagem registra as paradas na ordem calculada, o motorista, o veículo, os horários estimados e o manifesto, e todas as requisições e bolsas selecionadas passam para em trânsito.

#### AC-151 — Viagens concorrentes preservam a carga

- **Dado** duas tentativas simultâneas que disputam o mesmo veículo ou a mesma alocação
- **Quando** a expedição confirma ambas
- **Então** apenas uma saída é registrada e a tentativa rejeitada não altera suas outras requisições nem bolsas.

#### AC-152 — Histórico continua acessível

- **Dado** um transporte de destino único criado antes da mudança
- **Quando** a expedição ou o hospital autorizado consulta o histórico após a mudança
- **Então** o histórico mantém o destino, o trajeto, as bolsas e a situação registrados anteriormente.

### US-049 — Operar as paradas com a conta do motorista

Como motorista, quero abrir a viagem atribuída, conferir a carga por destino e registrar a entrega, para trabalhar com a próxima parada sempre visível.

#### AC-153 — A conta do motorista mostra o roteiro atribuído

- **Dado** um motorista autenticado com uma viagem atribuída e outra de outro motorista
- **Quando** ele abre o roteiro no celular
- **Então** ele vê apenas a viagem atribuída, a próxima parada, o endereço, a navegação e os identificadores das bolsas por parada. O acesso direto à outra viagem é recusado.

#### AC-154 — A entrega atualiza só a parada confirmada

- **Dado** uma viagem iniciada com duas paradas pendentes
- **Quando** o motorista atribuído confirma a primeira parada e repete a ação
- **Então** as bolsas e requisições daquela parada são entregues uma única vez, o horário e o responsável ficam registrados, a segunda parada continua em trânsito e o roteiro a apresenta como próxima.

#### AC-155 — A última entrega conclui as entregas da viagem

- **Dado** uma viagem com apenas a última parada pendente
- **Quando** o motorista atribuído confirma essa parada
- **Então** todas as entregas ficam concluídas e, se a viagem inclui retorno, o roteiro apresenta a volta ao hemocentro.

#### AC-156 — O hospital acompanha somente as próprias entregas

- **Dado** uma viagem com requisições de dois hospitais
- **Quando** um profissional de um dos hospitais consulta suas requisições
- **Então** ele vê a situação e os dados das próprias entregas, com acesso recusado aos dados das requisições e bolsas do outro hospital.

#### AC-157 — O veículo fica reservado durante o retorno

- **Dado** uma viagem com retorno ao hemocentro e todas as entregas concluídas
- **Quando** a expedição tenta reutilizar o veículo antes da confirmação do retorno e tenta novamente depois que o motorista registra a chegada
- **Então** a primeira tentativa é recusada e, após a chegada registrada, o veículo pode ser usado em outra viagem.

## Fora de escopo

- Distribuição automática entre vários veículos, coleta em múltiplos hemocentros, reotimização em trânsito e suporte a novos hemocomponentes.
- Navegação curva a curva dentro do Hemovia e encerramento operacional do retorno via GPS.
- Tratamento automatizado de entrega parcial, recusa de recebimento e devolução de bolsas.

## Suposições

| ID | Suposição | Status | Resolução |
|---|---|---|---|
| ASM-017 | O primeiro recorte reutiliza as alocações de hemácias do fluxo atual, com uma origem, um veículo, um motorista e a carga integral de cada requisição selecionada. | aberta | Validar o recorte antes de implementar. |
| ASM-018 | A expedição informa uma duração padrão de atendimento por parada. A opção de retorno começa desmarcada em cada viagem. | aberta | Validar os padrões com a expedição. |
| ASM-019 | Na viagem com retorno, a confirmação da chegada pelo motorista libera o veículo. | aberta | Proposta registrada no critério AC-157. Validar com a operação. |
| ASM-020 | O MVP usa um limite configurável de paradas para manter o cálculo exato dentro do tempo de resposta esperado. | aberta | Escolher o limite com uma medição e o tamanho típico das viagens. |

## Perguntas em aberto

| ID | Pergunta | Status | Resposta |
|---|---|---|---|
| Q-031 | Como o motorista acessa o roteiro e registra as entregas? | respondida | Usa conta própria vinculada à viagem. |
| Q-032 | O cálculo inclui retorno ao hemocentro? | respondida | A expedição escolhe o retorno por viagem. |
| Q-033 | Quando a entrega dá baixa nas bolsas nas viagens novas? | respondida | Na confirmação do motorista. |
