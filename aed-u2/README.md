# Projeto Integrador HemovIA — AED Unidade 2

**Equipe:** Alice Sena, Abraão Santos, Cecília Lopes, Matheus do Nascimento Vaz, Emily Raquel e Vinicius Wagner.

Esta entrega implementa e conecta os quatro algoritmos do escopo AED U2: roteirização pelo vizinho mais próximo, seleção FEFO por inserção ordenada, consulta do estoque por índice hash e compatibilidade ABO/Rh por matriz. A versão C está em `c/hemovia_aed_u2.c`; a versão Java integra o backend existente em `api/src/main/java`.

## Fluxo integrado

Ao alocar uma requisição, o caso de uso `AllocateBloodRequest` chama `ConfirmarReservaDeBolsas`. O estoque carrega bolsas elegíveis e bloqueia as linhas no banco; `Alocacao.confirmar` aplica o tipo ABO/Rh por `TipoSanguineo.podeDoarPara`, descarta validade expirada e ordena as bolsas compatíveis por `FefoInsertionOrder`. O adaptador de persistência monta um `HashMap<UUID, BloodBag>` para reencontrar por ID as entidades a reservar. Depois da reserva, `AllocateBloodRequest` chama `CalculateDeliveryRoute` e registra a rota. Para viagens com mais de uma parada, `PreviewTrip` semeia `StopSequenceOptimizer` com o percurso de `NearestNeighborRouteOrder`; o otimizador existente ainda escolhe a sequência final considerando prazos, prioridades, duração e retorno ao hemocentro.

O exemplo C percorre o mesmo núcleo de dados: o índice hash fornece as bolsas; a matriz elimina incompatíveis; a inserção ordenada produz a fila FEFO; então o algoritmo guloso calcula a sequência de paradas mais próxima para uma viagem. Ele usa coordenadas cartesianas sintéticas em quilômetros. A aplicação Java usa os tempos de viagem da matriz consultada pelo provedor de rotas.

## Equivalência comentada C ↔ Java

**Compatibilidade ABO/Rh.** `build_compatibility_matrix` preenche a tabela fixa `matrix[donor][recipient]`, com as 8 combinações de ABO/Rh. `BloodCompatibility.build` preenche a mesma relação com receptor na linha e doador na coluna; `canTransfuse` consulta os índices correspondentes. A orientação da tabela está transposta entre as linguagens e a ordem dos enums também difere (`O,A,B,AB` no C; `A,B,AB,O` no Java); os índices são locais a cada implementação e os argumentos ABO/Rh com nome preservam o mesmo resultado. As regras ABO são O doa para todos, A doa para A/AB, B doa para B/AB e AB doa para AB; Rh negativo doa para ambos e Rh positivo somente para positivo. Depois da construção, cada decisão custa O(1); construir a matriz é O(8²), uma constante fixa para os oito tipos. `BloodCompatibilityTest` verifica casos positivos, negativos e as 27 combinações aceitas.

**FEFO por inserção ordenada.** Em C, `fefo_insert` procura o primeiro nó com validade posterior e encaixa ali o novo ponteiro para bolsa; `select_compatible_fefo` só insere bolsas não vencidas e aceitas pela matriz. Em Java, `FefoInsertionOrder.sort` percorre a lista e desloca para a direita os itens com validade posterior antes de inserir a nova bolsa, mantendo estável a ordem de datas iguais. Ambos selecionam primeiro a bolsa que vence antes. Para n bolsas compatíveis, cada inserção pode percorrer/deslocar até n itens: O(n²) no pior caso e O(n) de memória auxiliar. A operação é executada no agregado real `Alocacao.confirmar` e os testes `AlocacaoTest` validam seleção, insuficiência e exclusão de bolsas inválidas.

**Índice hash de estoque.** A tabela C usa `hash_id`, baldes e encadeamento separado em `StockHash`; `stock_put` lida com colisão e evita IDs duplicados, enquanto `stock_find` percorre somente o balde calculado. No backend, `RequestAllocationStoreAdapter` constrói `HashMap<UUID, BloodBag>` e consulta por ID ao persistir os itens; usa também `HashSet` para rejeitar IDs que já tenham reserva ativa. Inserção e consulta são O(1) esperadas com distribuição adequada e O(n) no pior caso de colisões; o armazenamento da tabela é O(n). O adaptador ainda mantém os bloqueios pessimistas do banco, então o índice acelera a busca local sem substituir a garantia transacional.

**Vizinho mais próximo.** `nearest_neighbor` parte do hemocentro, varre todas as paradas ainda não visitadas e escolhe o menor tempo/distância disponível; repete até visitar todas. `NearestNeighborRouteOrder.find` realiza a mesma escolha gulosa na matriz Java, em que índice 0 é a origem e índices seguintes são as paradas. A cada uma das n iterações examina até n destinos, portanto custa O(n²), com O(n) memória para visitados e rota. Não garante o percurso globalmente mínimo; é uma heurística. Na aplicação, ela inicializa a melhor solução do planejador, que também considera janelas e prioridades. `StopSequenceOptimizerTest` cobre a escolha do próximo vizinho e paradas desconectadas; a busca de sequência completa pode custar O(n! · n) no pior caso, com o limite de paradas configurado no `PreviewTrip`.

## Casos de borda cobertos

- Matriz de sangue: doação universal O-, receptor O- rejeita A+, Rh positivo não doa para Rh negativo, e a relação completa contém 27 pares compatíveis.
- FEFO: filtra bolsas vencidas ou vencendo hoje, conserva a coleção de entrada e ordena por data crescente.
- Estoque hash: colisões usam listas por balde; ID repetido é rejeitado; busca ausente retorna `NULL` em C e `null` na camada Java equivalente.
- Roteirização: empate mantém a parada de menor índice; trecho negativo representa conexão ausente; se não houver próximo destino alcançável, o resultado é vazio/falha tratada.
- Integração POO: alocação insuficiente falha sem reserva parcial; reserva e rota ficam na mesma transação de `AllocateBloodRequest`.

## Compilar o programa C

Com GCC/Clang instalado, na raiz do repositório:

```sh
gcc -std=c11 -Wall -Wextra -pedantic aed-u2/c/hemovia_aed_u2.c -lm -o hemovia-aed-u2
./hemovia-aed-u2
```

O exemplo reserva duas bolsas compatíveis A+, vencendo após a data de referência, na ordem FEFO; consulta uma bolsa pelo hash e imprime a rota gulosa de três paradas. `stock_destroy` e `fefo_destroy` liberam todos os nós alocados.

## Testes Java da integração

Da pasta `api`, execute:

```sh
./mvnw test -Dtest=BloodCompatibilityTest,FefoQueueTest,AlocacaoTest,StopSequenceOptimizerTest
```

`BloodCompatibilityTest` cobre compatibilidade; `AlocacaoTest` cobre seleção integrada e FEFO; `StopSequenceOptimizerTest` cobre a heurística de vizinho mais próximo dentro do planejamento de viagem. O uso de índice hash é implementado no adaptador de estoque e validado pelos testes do fluxo de alocação.
