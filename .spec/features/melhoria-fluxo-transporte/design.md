# Desenho da melhoria do fluxo de transporte

## Trajeto pelas coordenadas do cadastro

A API resolve origem e destinos pelos IDs de hemocentro e hospital. A prévia de destino único e o cálculo durante a alocação passam a usar essas coordenadas. O provedor de roteamento recebe apenas coordenadas. As rotas já gravadas continuam legíveis pela API atual, inclusive com a geometria e os identificadores existentes.

A API diferencia cadastro incompleto, ausência de caminho viário e indisponibilidade do provedor. O frontend mantém a seleção na tela e orienta a ação correspondente. A versão de demonstração do frontend precisa representar as mesmas transições utilizadas por seus roteiros.

## Planejamento de várias paradas

A seleção envia IDs de alocações elegíveis, horário de saída, veículo, motorista, duração de atendimento e opção de retorno. O backend valida o vínculo da origem, deriva hospital, prioridade, prazo e bolsas da base e agrupa as alocações por destino. A inscrição do motorista na viagem identifica a conta autorizada. O cálculo de prévia pode ser repetido sem alterar estoque.

O provedor OSRM calcula uma matriz direcional de tempos dos pontos escolhidos. A API trata trechos sem caminho como indisponíveis. A sequência é avaliada pela hora de chegada mais o tempo de atendimento em cada hospital, com todos os prazos como restrições. Entre sequências viáveis, comparar a soma dos minutos desde a saída até a entrega nas prioridades crítica, alta, média e baixa, nessa ordem. Se esses valores empatarem, comparar a duração total e usar a ordem dos IDs como desempate estável. A chamada de trajeto fornece a geometria e a distância para a sequência escolhida. O resumo inclui a volta quando selecionada. Uma estimativa inviável identifica as entregas em conflito e impede a saída.

A proposta é usar busca exata com poda e limitar o tamanho da rota no MVP. O limite de paradas deve ser definido com uma medição da API e com a quantidade típica de hospitais por viagem. Os testes usam relógio fixo e matriz viária controlada.

## Viagem, parada e manifesto

Uma viagem registra um hemocentro, um veículo, o motorista atribuído, a versão do roteiro aprovado e paradas ordenadas. Cada parada liga o hospital às alocações e preserva o manifesto derivado das reservas. A API de saída revalida o plano, os prazos, a reserva, o motorista e o veículo, incluindo colisões com saídas do fluxo anterior. Reserva de uso do veículo, vínculo das alocações e transições de requisições e bolsas passam ou falham na mesma transação.

A confirmação usa o identificador da parada, o vínculo do motorista à viagem e uma transição idempotente. Só as alocações e bolsas daquela parada mudam de estado. A confirmação da última parada conclui as entregas. Com retorno habilitado, a proposta é manter o veículo em uso até o motorista registrar a chegada ao hemocentro. Sem retorno, a última entrega libera o veículo. As viagens antigas continuam acessíveis e seguem o recebimento original pelo hospital.

## Telas e permissões

A expedição seleciona requisições por hospital, revisa o roteiro calculado e confirma a saída. O motorista abre a visão móvel com próxima parada, endereço, navegação externa e bolsas daquela entrega. O hospital acompanha o andamento das suas requisições. Cada operação verifica o vínculo correspondente no servidor.

## Prova e integração

Os critérios de duração e sequência recebem cenários determinísticos. As transições e a concorrência recebem testes de integração com PostgreSQL. As telas recebem testes Playwright e o fluxo entre repositórios recebe um cenário integrado do planejamento à última confirmação. Cada critério tem ao menos um teste executável com a anotação correspondente e resultado atribuível pelo verificador TAP. A aprovação exige `verify melhoria-fluxo-transporte` e `audit --ci` com sucesso.

O motor da skill agrupa tarefas por arquivos compartilhados e a dependência de contrato também precisa ser respeitada. Como frontend e backend são repositórios Git distintos, a execução recomendada é manual e sequencial nos checkouts próprios. Os commits devem citar a mesma tarefa quando a mudança envolve ambos.
