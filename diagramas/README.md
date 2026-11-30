# Projeto Integrador: Rota Vital (Hemovia) — Documentação e Diagramas UML

---

## Arquitetura e demonstração atual

- [Deploy atual no Lightsail](../docs/arquitetura/diagramas/deploy-atual.md)
- [Relatório de redes e observabilidade](../docs/observabilidade/relatorio.pdf) e [evidências](../docs/observabilidade/evidencias/)
- [Histórias em BDD](../docs/historias.md) e [README do projeto](../README.md)

## Sumário

- [Arquitetura e demonstração atual](#arquitetura-e-demonstração-atual)
- [Sobre os Diagramas](#sobre-os-diagramas)
- [Guia Rápido de Notação UML](#guia-rápido-de-notação-uml)
- [1. Programação Orientada a Objetos (POO)](#1-programação-orientada-a-objetos-poo)
  - [POO — Unidade 1: Modelo de Domínio, CRUDs e Regras de Validade](#poo--unidade-1-modelo-de-domínio-cruds-e-regras-de-validade)
    - [POOUS01 — Cadastro de Doação e Entrada de Bolsa no Estoque](#poous01)
    - [POOUS02 — Cadastro e Controle de Validade das Bolsas de Sangue](#poous02)
    - [POOUS03 — Gestão de Cadastro de Hospitais](#poous03)
    - [POOUS04 — Emissão de Requisições Hospitalares](#poous04)
    - [POOUS05 — Tela Inicial da Aplicação (Visão Geral do Sistema)](#poous05)
  - [POO — Unidade 2: Aplicação Integrada, Regras de Negócio e Concorrência](#poo--unidade-2-aplicação-integrada-regras-de-negócio-e-concorrência)
    - [POOUS06 — Processamento e Matching de Requisições (Compatibilidade + FEFO)](#poous06)
    - [POOUS07 — Integração com Módulo de Roteirização e Exibição de Rotas](#poous07)
    - [POOUS08 — Integração dos Painéis de Monitoramento e Estatística](#poous08)
    - [POOUS09 — Início de Transporte e Monitoramento de Cadeia Fria](#poous09)
    - [POOUS10 — Cancelamento de Requisição com Liberação Automática de Estoque](#poous10)
    - [POOUS11 — Confirmação do Recebimento e Baixa de Entrega](#poous11)
    - [POOUS12 — Bloqueio de Concorrência na Reserva Simultânea de Bolsas](#poous12)
- [2. Algoritmos e Estruturas de Dados (AED)](#2-algoritmos-e-estruturas-de-dados-aed)
  - [AED — Unidade 1: Estruturas de Dados Básicas de Domínio](#aed--unidade-1-estruturas-de-dados-básicas-de-domínio)
    - [AEDUS01 — Fila de Processamento de Requisições Hospitalares](#aedus01)
    - [AEDUS02 — Estrutura de Lista para Armazenamento Geral de Bolsas no Estoque](#aedus02)
    - [AEDUS03 — Pilha de Histórico e Reversão de Operações de Estoque (Undo Log)](#aedus03)
  - [AED — Unidade 2: Algoritmos Avançados e Otimização](#aed--unidade-2-algoritmos-avançados-e-otimização)
    - [AEDUS04 — Roteirização e Caminho Mínimo por Grafo (Dijkstra)](#aedus04)
    - [AEDUS05 — Priorização de Validade por FEFO (Heap / Fila de Prioridade)](#aedus05)
    - [AEDUS06 — Indexação de Estoque por Tabela Hash](#aedus06)
    - [AEDUS07 — Matriz de Compatibilidade Sanguínea ABO/Rh](#aedus07)
    - [AEDUS08 — Ordenação por MergeSort/QuickSort para Relatório de Validades](#aedus08)
    - [AEDUS09 — Busca Binária em Vetor Estático de Hospitais Indexados](#aedus09)
    - [AEDUS10 — Buffer Circular em Memória para Leitura de Telemetria](#aedus10)
- [3. Estatística e Probabilidade (EST)](#3-estatística-e-probabilidade-est)
  - [EST — Unidade 1: Análise Descritiva e Painel Inicial](#est--unidade-1-análise-descritiva-e-painel-inicial)
    - [ESTUS01 — Análise Descritiva do Estoque por Tipo Sanguíneo e Componente](#estus01)
    - [ESTUS02 — Métricas de Tendência Central e Dispersão para Demanda](#estus02)
    - [ESTUS03 — Análise de Tempos de Atendimento e Entrega Logística](#estus03)
  - [EST — Unidade 2: Análise Probabilística e Modelagem](#est--unidade-2-análise-probabilística-e-modelagem)
    - [ESTUS04 — Análise Probabilística de Desabastecimento por Tipo Sanguíneo](#estus04)
    - [ESTUS05 — Cálculo da Taxa de Descarte por Vencimento de Validade](#estus05)
    - [ESTUS06 — Previsão Simples de Demanda por Média Móvel / Regressão](#estus06)
    - [ESTUS07 — Painel Consolidado de Indicadores e Integração REST](#estus07)
- [4. Infraestrutura de Software (SO)](#4-infraestrutura-de-software-so)
  - [SO — Unidade 1: CI/CD, Deploy Inicial e Concorrência](#so--unidade-1-cicd-deploy-inicial-e-concorrência)
    - [SOUS01 — Esteira de Integração e Entrega Contínua (Pipeline CI/CD)](#sous01)
    - [SOUS02 — Deploy Contínuo e Publicação da Aplicação em Nuvem](#sous02)
    - [SOUS03 — Processamento Concorrente Multi-Thread para Telemetria](#sous03)
  - [SO — Unidade 2: Arquitetura, Cenários e Sincronização](#so--unidade-2-arquitetura-cenários-e-sincronização)
    - [SOUS04 — Sincronização e Prevenção de Condições de Corrida](#sous04)
    - [SOUS05 — Dimensionamento e Modelagem para Três Cenários de Carga](#sous05)
    - [SOUS06 — Estimativa e Planilha de Orçamento da Infraestrutura em Nuvem](#sous06)
    - [SOUS07 — Rollback Automatizado no Pipeline de Deploy](#sous07)
- [5. Infraestrutura de Comunicação / Redes (RSD)](#5-infraestrutura-de-comunicação--redes-rsd)
  - [RSD — Unidade 1: Topologia, Requisitos e Protocolos](#rsd--unidade-1-topologia-requisitos-e-protocolos)
    - [RSDUS01 — Projeto da Topologia de Rede da Hemorrede](#rsdus01)
    - [RSDUS02 — Mapeamento de Requisitos de Negócio em Requisitos Técnicos](#rsdus02)
    - [RSDUS03 — Especificação dos Protocolos e Contratos de Telemetria](#rsdus03)
  - [RSD — Unidade 2: Benchmarking, Painel de Rede e Implantação](#rsd--unidade-2-benchmarking-painel-de-rede-e-implantação)
    - [RSDUS04 — Benchmarking de Métricas de Rede (Latência, Vazão e Perda)](#rsdus04)
    - [RSDUS05 — Monitoramento das Taxas de Erro HTTP (4xx e 5xx)](#rsdus05)
    - [RSDUS06 — Painel de Monitoramento da Qualidade de Rede e Telemetria](#rsdus06)
    - [RSDUS07 — Plano de Migração e Implantação do Ambiente de Rede](#rsdus07)
    - [RSDUS08 — Implantação do Ambiente de Comunicação em Produção](#rsdus08)

---

## Sobre os Diagramas

Este catálogo reúne diagramas Mermaid para **44 histórias** do backlog acadêmico, organizadas pelas cinco disciplinas. Os cenários descrevem requisitos de aceite de cada história. Os links em [Arquitetura e demonstração atual](#arquitetura-e-demonstração-atual) registram a configuração e as evidências da demo.

Cada diagrama mapeia:
1. **O Fluxo Principal (Caminho Feliz / Critério de Aceitação Positivo)**;
2. **Os Fluxos de Exceção e Erro (Cenários Negativos, Validações e Regras de Negócio)**;
3. **Decisões lógicas, transições de estado de entidades e subprocessos compostos**.

---

## Guia Rápido de Notação UML

Os diagramas de estados (`stateDiagram-v2`) mostram transições. Os fluxogramas (`flowchart`) mostram etapas de CI, deploy e recuperação.

| Formato da Forma | Descrição | Exemplo no HemovIA |
| :--- | :--- | :--- |
| 🔵 `[*]` (Início) | Ponto de entrada do fluxo | Recepção de requisição REST ou evento de sensor |
| ⚫ `[*]` (Fim) | Término do fluxo | Resposta HTTP (200, 201, 400, 422) ou conclusão |
| ⬛ `Bloco Simples` | Ação ou Estado atômico | Alteração de status da bolsa, persistência no banco |
| 🔷 `Transição com [Condição]` | Decisão lógica (if/else) | "Validade expirada?", "Saldo suficiente?", "Lock obtido?" |
| 🟦 `Bloco Composto { ... }` | Subprocesso detalhado | Agrupamento de validações internas ou regras de domínio |

---

# 1. Programação Orientada a Objetos (POO)

## POO — Unidade 1: Modelo de Domínio, CRUDs e Regras de Validade

---

<a id="poous01"></a>
### POOUS01 — Cadastro de Doação e Entrada de Bolsa no Estoque
* **Cenário Positivo:** Registro de doação válido gera entidade com UUID e insere bolsa com status `AVAILABLE`.
* **Cenário Negativo:** Dados sintéticos incompletos disparam erro de validação e retornam HTTP `400 Bad Request`.

```mermaid
stateDiagram-v2
    [*] --> ReceberDoacao

    state "Receber Registro de Doação" as ReceberDoacao {
        [*] --> ValidarCampos
        state "Validar Campos<br/>Obrigatórios" as ValidarCampos
        state "Validar Centro<br/>de Coleta" as ValidarCentro
        ValidarCampos --> ValidarCentro
    }

    ReceberDoacao --> RejeitarDoacao : Centro de coleta<br/>ausente / vazio
    ReceberDoacao --> PersistirDoacao : Dados sintéticos<br/>válidos

    state "Rejeição de Doação" as RejeitarDoacao {
        [*] --> InterceptarErro
        state "Interceptar Erro<br/>de Validação" as InterceptarErro
        state "Retornar HTTP<br/>400 Bad Request" as Retornar400
        InterceptarErro --> Retornar400
    }

    state "Registrar Doação e Bolsa" as PersistirDoacao {
        [*] --> CriarDoacao
        state "Criar Doação Sintética<br/>com UUID Único" as CriarDoacao
        state "Gerar Bolsa com<br/>Status AVAILABLE" as GerarBolsa
        state "Persistir no Banco<br/>(PostgreSQL)" as SalvarBD
        state "Retornar Confirmação<br/>de Registro" as RetornarSucesso
        CriarDoacao --> GerarBolsa
        GerarBolsa --> SalvarBD
        SalvarBD --> RetornarSucesso
    }

    RejeitarDoacao --> [*]
    PersistirDoacao --> [*]
```

---

<a id="poous02"></a>
### POOUS02 — Cadastro e Controle de Validade das Bolsas de Sangue
* **Cenário Positivo:** Bolsa com validade futura é cadastrada com sucesso com status `AVAILABLE`.
* **Cenário Negativo:** Tentativa de cadastrar bolsa com data retroativa lança `BloodBagExpiredException` e aborta.

```mermaid
stateDiagram-v2
    [*] --> ReceberBolsa

    state "Receber Cadastro de Bolsa" as ReceberBolsa {
        [*] --> LerDados
        state "Ler Dados do<br/>Hemocomponente" as LerDados
        state "Comparar Validade<br/>com Data Atual" as CompararData
        LerDados --> CompararData
    }

    ReceberBolsa --> TratarVencida : Validade <= Data Atual<br/>(Bolsa Vencida)
    ReceberBolsa --> SalvarDisponivel : Validade > Data Atual<br/>(Bolsa Válida)

    state "Tratamento de Bolsa Vencida" as TratarVencida {
        [*] --> DispararExcecao
        state "Disparar Exceção<br/>BloodBagExpiredException" as DispararExcecao
        state "Abortar Operação<br/>de Cadastro" as AbortarCad
        DispararExcecao --> AbortarCad
    }

    state "Registrar Bolsa Disponível" as SalvarDisponivel {
        [*] --> SetAvailable
        state "Atribuir Status<br/>AVAILABLE" as SetAvailable
        state "Persistir Bolsa<br/>no PostgreSQL" as PersistirBolsa
        state "Confirmar Registro<br/>com Sucesso" as ConfirmarReg
        SetAvailable --> PersistirBolsa
        PersistirBolsa --> ConfirmarReg
    }

    TratarVencida --> [*]
    SalvarDisponivel --> [*]
```

---

<a id="poous03"></a>
### POOUS03 — Gestão de Cadastro de Hospitais
* **Cenário Positivo:** Inserção de dados hospitalares válidos (nome, cidade, lat/long) persiste a entidade no PostgreSQL.
* **Cenário Negativo:** Coordenadas fora do padrão (-90..90, -180..180) resultam em rejeição e HTTP `400 Bad Request`.

```mermaid
stateDiagram-v2
    [*] --> ReceberCadastro

    state "Receber Cadastro de Hospital" as ReceberCadastro {
        [*] --> ValidarCampos
        state "Validar Estrutura<br/>do Payload" as ValidarCampos
        state "Validar Coordenadas<br/>(Latitude/Longitude)" as ValidarCoords
        ValidarCampos --> ValidarCoords
    }

    ReceberCadastro --> ErroValidacao : Coordenadas Inválidas<br/>(ex: Lat 105.00)
    ReceberCadastro --> SalvarHospital : Dados e Coordenadas<br/>Válidos

    state "Falha de Validação" as ErroValidacao {
        [*] --> RejeitarReq
        state "Rejeitar Requisição<br/>pelo Domínio" as RejeitarReq
        state "Retornar HTTP<br/>400 Bad Request" as Retornar400
        RejeitarReq --> Retornar400
    }

    state "Persistir Hospital" as SalvarHospital {
        [*] --> AtribuirUUID
        state "Atribuir UUID Único<br/>ao Hospital" as AtribuirUUID
        state "Persistir Entidade<br/>no PostgreSQL" as SalvarPostgres
        state "Retornar HTTP<br/>201 Created" as Retornar201
        AtribuirUUID --> SalvarPostgres
        SalvarPostgres --> Retornar201
    }

    ErroValidacao --> [*]
    SalvarHospital --> [*]
```

---

<a id="poous04"></a>
### POOUS04 — Emissão de Requisições Hospitalares
* **Cenário Positivo:** Hospital emite pedido com quantidade e tipo válidos; requisição é salva com status `PENDING`.
* **Cenário Negativo:** Quantidade menor ou igual a zero é rejeitada pelo validador do Spring Boot com HTTP `400 Bad Request`.

```mermaid
stateDiagram-v2
    [*] --> ReceberRequisicao

    state "Receber Solicitação de Requisição" as ReceberRequisicao {
        [*] --> InterceptarPayload
        state "Interceptar Payload<br/>via API REST" as InterceptarPayload
        state "Validar Quantidade<br/>e Parâmetros" as ValidarParam
        InterceptarPayload --> ValidarParam
    }

    ReceberRequisicao --> RejeitarRequisicao : Quantidade <= 0 ou<br/>Parâmetros Inválidos
    ReceberRequisicao --> CriarRequisicao : Quantidade > 0 e<br/>Hospital Válido

    state "Rejeição de Requisição" as RejeitarRequisicao {
        [*] --> GerarErro
        state "Gerar Erro de<br/>Validação" as GerarErro
        state "Retornar HTTP<br/>400 Bad Request" as Retornar400
        GerarErro --> Retornar400
    }

    state "Criar Requisição Válida" as CriarRequisicao {
        [*] --> SetPending
        state "Definir Status<br/>Inicial PENDING" as SetPending
        state "Gravar Requisição<br/>no Banco de Dados" as GravarBD
        state "Retornar ID de<br/>Acompanhamento (201)" as Retornar201
        SetPending --> GravarBD
        GravarBD --> Retornar201
    }

    RejeitarRequisicao --> [*]
    CriarRequisicao --> [*]
```

---

<a id="poous05"></a>
### POOUS05 — Tela Inicial da Aplicação (Visão Geral do Sistema)
* **Cenário Positivo:** Consulta inicial retorna resumo consolidado do banco (total de bolsas, requisições pendentes e status operacional).
* **Cenário Negativo:** Falha de comunicação com o PostgreSQL exibe estado degradado amigável sem interromper a execução.

```mermaid
stateDiagram-v2
    [*] --> AcessarTelaInicial

    state "Acessar Rota Inicial" as AcessarTelaInicial {
        [*] --> ChamarServico
        state "Chamar Serviço<br/>de Visão Geral" as ChamarServico
        state "Testar Conexão<br/>com Banco de Dados" as TestarBD
        ChamarServico --> TestarBD
    }

    AcessarTelaInicial --> FalhaConexao : Banco de Dados<br/>Indisponível
    AcessarTelaInicial --> CarregarResumo : Conexão com BD<br/>Operacional

    state "Tratamento de Indisponibilidade" as FalhaConexao {
        [*] --> CapturarExcecao
        state "Capturar Exceção<br/>de Conectividade" as CapturarExcecao
        state "Exibir Mensagem<br/>Amigável ao Usuário" as ExibirMsg
        CapturarExcecao --> ExibirMsg
    }

    state "Carregar Resumo do Sistema" as CarregarResumo {
        [*] --> ConsultarBolsas
        state "Consultar Total de<br/>Bolsas em Estoque" as ConsultarBolsas
        state "Consultar Total de<br/>Requisições Pendentes" as ConsultarReqs
        state "Obter Indicador<br/>de Status Online" as StatusOnline
        state "Renderizar Tela Inicial<br/>com Resumo Geral" as RenderizarUI
        ConsultarBolsas --> ConsultarReqs
        ConsultarReqs --> StatusOnline
        StatusOnline --> RenderizarUI
    }

    FalhaConexao --> [*]
    CarregarResumo --> [*]
```

---

## POO — Unidade 2: Aplicação Integrada, Regras de Negócio e Concorrência

---

<a id="poous06"></a>
### POOUS06 — Processamento e Matching de Requisições (Compatibilidade + FEFO)
* **Cenário Positivo:** Identifica bolsas compatíveis via matriz ABO/Rh e reserva as de menor validade (FEFO), alterando status para `RESERVED` e da requisição para `ALLOCATED`.
* **Cenário Negativo:** Quantidade de bolsas compatíveis insuficiente lança `InsufficientInventoryException` e aborta a alocação sem alterar estados.

```mermaid
stateDiagram-v2
    [*] --> IniciarMatching

    state "Processar Matching" as IniciarMatching {
        [*] --> ConsultarMatriz
        state "Consultar Matriz<br/>de Compatibilidade ABO/Rh" as ConsultarMatriz
        state "Filtrar Bolsas<br/>Compatíveis no Estoque" as FiltrarBolsas
        ConsultarMatriz --> FiltrarBolsas
    }

    IniciarMatching --> ChecarEstoque

    state "Verificar Saldo" as ChecarEstoque {
        [*] --> CompararQuantidades
        state "Comparar Quantidade<br/>Compatível vs Solicitada" as CompararQuantidades
    }

    ChecarEstoque --> EstoqueInsuficiente : Saldo Compatível <<br/>Quantidade Solicitada
    ChecarEstoque --> AlocarFEFO : Saldo Compatível >=<br/>Quantidade Solicitada

    state "Estoque Insuficiente" as EstoqueInsuficiente {
        [*] --> AbortarReserva
        state "Abortar Reserva e<br/>Manter Bolsas Inalteradas" as AbortarReserva
        state "Lançar Exceção<br/>InsufficientInventoryException" as LancarInsuficiente
        AbortarReserva --> LancarInsuficiente
    }

    state "Alocação FEFO" as AlocarFEFO {
        [*] --> OrdenarFEFO
        state "Ordenar Bolsas por Menor<br/>Data de Validade (FEFO)" as OrdenarFEFO
        state "Selecionar Bolsas<br/>Mais Próximas do Vencimento" as SelecionarBolsas
        state "Atualizar Bolsas para<br/>Status RESERVED" as SetReserved
        state "Atualizar Requisição para<br/>Status ALLOCATED" as SetAllocated
        OrdenarFEFO --> SelecionarBolsas
        SelecionarBolsas --> SetReserved
        SetReserved --> SetAllocated
    }

    EstoqueInsuficiente --> [*]
    AlocarFEFO --> [*]
```

---

<a id="poous07"></a>
### POOUS07 — Integração com Módulo de Roteirização e Exibição de Rotas
* **Cenário Positivo:** Calcula rota ótima via Dijkstra e acopla a sequência de vértices e tempo estimado à alocação de transporte.
* **Cenário Negativo:** Hospital sem arestas conectadas no grafo dispara `InvalidRouteException` e reverte a alocação das bolsas.

```mermaid
stateDiagram-v2
    [*] --> DispararRoteamento

    state "Calcular Rota Ótima" as DispararRoteamento {
        [*] --> ObterNos
        state "Identificar Vértices Origem<br/>(Hemocentro) e Destino (Hospital)" as ObterNos
        state "Executar Algoritmo de<br/>Dijkstra no Grafo" as ExecutarDijkstra
        ObterNos --> ExecutarDijkstra
    }

    DispararRoteamento --> RotaInvalida : Destino Inacessível<br/>(Sem Conexão no Grafo)
    DispararRoteamento --> RotaSucesso : Menor Caminho<br/>Calculado com Sucesso

    state "Falha de Roteamento" as RotaInvalida {
        [*] --> DispararExcecaoRota
        state "Disparar Exceção<br/>InvalidRouteException" as DispararExcecaoRota
        state "Reverter Reserva<br/>das Bolsas no Estoque" as ReverterEstoque
        state "Notificar Falha<br/>no Cálculo Logístico" as NotificarFalha
        DispararExcecaoRota --> ReverterEstoque
        ReverterEstoque --> NotificarFalha
    }

    state "Acoplar Rota ao Transporte" as RotaSucesso {
        [*] --> ExtrairDadosRota
        state "Extrair Sequência de Vértices,<br/>Distância e Tempo Estimado" as ExtrairDadosRota
        state "Vincular Rota aos Objetos<br/>Allocation e Transport" as VincularObjetos
        state "Retornar Resposta da API<br/>com Rota Acoplada" as RetornarResposta
        ExtrairDadosRota --> VincularObjetos
        VincularObjetos --> RetornarResposta
    }

    RotaInvalida --> [*]
    RotaSucesso --> [*]
```

---

<a id="poous08"></a>
### POOUS08 — Integração dos Painéis de Monitoramento e Estatística
* **Cenário Positivo:** Endpoint `/dashboard/summary` agrega dados reais de estoque, distribuição estatística e telemetria da rede.
* **Cenário Negativo:** Banco recém-instanciado sem registros retorna estrutura com contadores zerados sem disparar `NullPointerException`.

```mermaid
stateDiagram-v2
    [*] --> ReceberGetDashboard

    state "Receber GET /summary" as ReceberGetDashboard {
        [*] --> ConsultarModulos
        state "Consultar Dados de POO,<br/>Estatística (EST) e Redes (RSD)" as ConsultarModulos
    }

    ReceberGetDashboard --> BaseZerada : Banco Recém-Instanciado<br/>(Sem Registros)
    ReceberGetDashboard --> BasePopulada : Banco com Dados e<br/>Registros Ativos

    state "Tratar Base Zerada" as BaseZerada {
        [*] --> EvitarNullPointer
        state "Proteger Operações contra<br/>NullPointerException" as EvitarNullPointer
        state "Montar JSON Estruturado<br/>com Indicadores Zerados" as MontarJSONZerado
        state "Retornar HTTP 200 OK<br/>com Estrutura Válida" as Retornar200Zerado
        EvitarNullPointer --> MontarJSONZerado
        MontarJSONZerado --> Retornar200Zerado
    }

    state "Consolidar Métricas Dinâmicas" as BasePopulada {
        [*] --> CalcularEstoque
        state "Calcular Percentual e<br/>Disponibilidade de Estoque" as CalcularEstoque
        state "Agregar Telemetria e<br/>Dados da Cadeia Fria" as AgregarCadeiaFria
        state "Consolidar Resumo<br/>em Payload Único" as ConsolidarPayload
        state "Retornar HTTP 200 OK<br/>com Métricas Atualizadas" as Retornar200Sucesso
        CalcularEstoque --> AgregarCadeiaFria
        AgregarCadeiaFria --> ConsolidarPayload
        ConsolidarPayload --> Retornar200Sucesso
    }

    BaseZerada --> [*]
    BasePopulada --> [*]
```

---

<a id="poous09"></a>
### POOUS09 — Início de Transporte e Monitoramento de Cadeia Fria
* **Cenário Positivo:** Alocação transiciona para `IN_TRANSIT`, gerando entidade `Transport` e ativando telemetria térmica.
* **Cenário Negativo:** Tentativa de iniciar transporte de requisição não alocada (`PENDING` ou `CANCELLED`) lança `IllegalStateException`.

```mermaid
stateDiagram-v2
    [*] --> ReceberStartTransporte

    state "Receber POST /transports/start" as ReceberStartTransporte {
        [*] --> BuscarAlocacao
        state "Localizar Requisição<br/>pelo ID da Alocação" as BuscarAlocacao
        state "Verificar Status Operacional<br/>da Requisição" as ChecarStatusReq
        BuscarAlocacao --> ChecarStatusReq
    }

    ReceberStartTransporte --> StatusInvalido : Status != ALLOCATED<br/>(ex: PENDING / CANCELLED)
    ReceberStartTransporte --> IniciarViagem : Status == ALLOCATED<br/>(Alocação Confirmada)

    state "Bloqueio de Início Indevido" as StatusInvalido {
        [*] --> LancarIllegalState
        state "Lançar Exceção<br/>IllegalStateException" as LancarIllegalState
        state "Manter Base e Estoque<br/>Inalterados" as ManterBase
        LancarIllegalState --> ManterBase
    }

    state "Iniciar Viagem e Rastreio" as IniciarViagem {
        [*] --> TransicionarBolsas
        state "Atualizar Status das Bolsas<br/>para IN_TRANSIT" as TransicionarBolsas
        state "Atualizar Requisição<br/>para IN_TRANSIT" as TransicionarReq
        state "Criar Entidade Transport<br/>(Rota + Veículo + Bolsas)" as CriarTransport
        state "Ativar Rastreamento e<br/>Telemetria de Temperatura" as IniciarTelemetria
        state "Retornar HTTP<br/>201 Created" as Retornar201Created
        TransicionarBolsas --> TransicionarReq
        TransicionarReq --> CriarTransport
        CriarTransport --> IniciarTelemetria
        IniciarTelemetria --> Retornar201Created
    }

    StatusInvalido --> [*]
    IniciarViagem --> [*]
```

---

<a id="poous10"></a>
### POOUS10 — Cancelamento de Requisição com Liberação Automática de Estoque
* **Cenário Positivo:** Cancelamento de requisição `ALLOCATED` reverte as bolsas `RESERVED` para `AVAILABLE` no estoque e atualiza requisição para `CANCELLED`.
* **Cenário Negativo:** Tentativa de cancelar requisição com transporte já `IN_TRANSIT` é rejeitada com HTTP `422 Unprocessable Entity`.

```mermaid
stateDiagram-v2
    [*] --> ReceberCancelamento

    state "Receber POST /cancel" as ReceberCancelamento {
        [*] --> LocalizarRequisicao
        state "Localizar Requisição<br/>pelo ID" as LocalizarRequisicao
        state "Avaliar Estado Atual<br/>da Operação" as AvaliarEstado
        LocalizarRequisicao --> AvaliarEstado
    }

    ReceberCancelamento --> CancelamentoBloqueado : Status == IN_TRANSIT<br/>(Transporte em Andamento)
    ReceberCancelamento --> CancelamentoAtomico : Status == ALLOCATED<br/>ou Status == PENDING

    state "Recusa de Cancelamento" as CancelamentoBloqueado {
        [*] --> Retornar422
        state "Retornar HTTP 422<br/>Unprocessable Entity" as Retornar422
        state "Preservar Transporte<br/>e Bolsas Ativos" as PreservarTransporte
        Retornar422 --> PreservarTransporte
    }

    state "Executar Estorno Atômico" as CancelamentoAtomico {
        [*] --> SetCancelled
        state "Atualizar Requisição<br/>para CANCELLED" as SetCancelled
        state "Reverter Bolsas RESERVED<br/>para AVAILABLE no Estoque" as ReverterBolsas
        state "Confirmar Cancelamento<br/>com Sucesso (200 OK)" as ConfirmarCancelamento
        SetCancelled --> ReverterBolsas
        ReverterBolsas --> ConfirmarCancelamento
    }

    CancelamentoBloqueado --> [*]
    CancelamentoAtomico --> [*]
```

---

<a id="poous11"></a>
### POOUS11 — Confirmação do Recebimento e Baixa de Entrega
* **Cenário Positivo:** Confirmação de recebimento transiciona `Transport`, `Request` e bolsas para `DELIVERED`, gravando o timestamp final da operação.
* **Cenário Negativo:** Baixa em transporte com status divergente de `IN_TRANSIT` resulta em erro de regra de negócio.

```mermaid
stateDiagram-v2
    [*] --> ReceberBaixaEntrega

    state "Receber POST /complete" as ReceberBaixaEntrega {
        [*] --> BuscarTransporte
        state "Localizar Transporte<br/>pelo ID" as BuscarTransporte
        state "Verificar se Transporte<br/>está em Trânsito" as ChecarEmTransito
        BuscarTransporte --> ChecarEmTransito
    }

    ReceberBaixaEntrega --> BaixaInvalida : Status != IN_TRANSIT<br/>(Transporte Não Iniciado)
    ReceberBaixaEntrega --> ConcluirEntrega : Status == IN_TRANSIT<br/>(Chegada Confirmada)

    state "Rejeição de Baixa" as BaixaInvalida {
        [*] --> DispararErroRegra
        state "Disparar Erro de Regra:<br/>Apenas em trânsito concluem" as DispararErroRegra
        state "Retornar HTTP<br/>400 Bad Request" as Retornar400Erro
        DispararErroRegra --> Retornar400Erro
    }

    state "Efetivar Entrega Final" as ConcluirEntrega {
        [*] --> SetDeliveredTransport
        state "Atualizar Status do Transporte<br/>para DELIVERED" as SetDeliveredTransport
        state "Atualizar Requisição e Bolsas<br/>para DELIVERED" as SetDeliveredReq
        state "Registrar Timestamp Exato<br/>de Conclusão" as GravarDataHora
        state "Alimentar Estatísticas de Tempo<br/>de Atendimento da Rede" as AlimentarStats
        state "Retornar HTTP 200 OK<br/>com Entrega Concluída" as Retornar200Entrega
        SetDeliveredTransport --> SetDeliveredReq
        SetDeliveredReq --> GravarDataHora
        GravarDataHora --> AlimentarStats
        AlimentarStats --> Retornar200Entrega
    }

    BaixaInvalida --> [*]
    ConcluirEntrega --> [*]
```

---

<a id="poous12"></a>
### POOUS12 — Bloqueio de Concorrência na Reserva Simultânea de Bolsas
* **Cenário Positivo:** Bloqueio pessimista (`@Lock(PESSIMISTIC_WRITE)`) garante que duas threads disputando a mesma bolsa serializem o acesso, reservando apenas para uma requisição.
* **Cenário Negativo:** Exceção durante a transação aciona rollback automático sem deixar bolsas bloqueadas em estado inconsistente.

```mermaid
stateDiagram-v2
    [*] --> RequisicoesConcorrentes

    state "Requisições Concorrentes Disparadas" as RequisicoesConcorrentes {
        [*] --> DisputarLock
        state "Req A e Req B Disputam Trava<br/>PESSIMISTIC_WRITE no Banco" as DisputarLock
    }

    RequisicoesConcorrentes --> ThreadVencedora : Thread 1 Adquire o Lock<br/>da Linha da Bolsa
    RequisicoesConcorrentes --> TratarFalhaTransacao : Falha Inesperada na Escrita<br/>antes do Commit

    state "Processamento Thread 1 (Vencedora)" as ThreadVencedora {
        [*] --> ReservarBolsa
        state "Alterar Bolsa para RESERVED<br/>e Concluir Transação" as ReservarBolsa
        state "Liberar Trava (Lock)<br/>no Banco de Dados" as LiberarLock
        state "Thread 2 Acessa a Mesma Bolsa<br/>e Detecta Indisponibilidade" as Thread2Acessa
        state "Thread 2 Lança com Segurança:<br/>InsufficientInventoryException" as Thread2Falha
        ReservarBolsa --> LiberarLock
        LiberarLock --> Thread2Acessa
        Thread2Acessa --> Thread2Falha
    }

    state "Rollback Automático (@Transactional)" as TratarFalhaTransacao {
        [*] --> InterceptarErroCommit
        state "Interceptar Falha de Conexão<br/>ou Erro de Banco" as InterceptarErroCommit
        state "Executar Rollback Completo<br/>da Transação" as ExecutarRollback
        state "Garantir que Nenhuma Bolsa<br/>Fique Presa em RESERVED" as GarantirConsistencia
        InterceptarErroCommit --> ExecutarRollback
        ExecutarRollback --> GarantirConsistencia
    }

    ThreadVencedora --> [*]
    TratarFalhaTransacao --> [*]
```

---

# 2. Algoritmos e Estruturas de Dados (AED)

## AED — Unidade 1: Estruturas de Dados Básicas de Domínio

---

<a id="aedus01"></a>
### AEDUS01 — Fila de Processamento de Requisições Hospitalares
* **Cenário Positivo:** Inserção (`enqueue`) e remoção (`dequeue`) de requisições respeitam rigorosamente a ordem de chegada (FIFO).
* **Cenário Negativo:** Operação de `dequeue` em fila vazia lança `EmptyQueueException` sem corromper referências.

```mermaid
stateDiagram-v2
    [*] --> OperacaoFila

    state "Operação na Fila FIFO" as OperacaoFila {
        [*] --> IdentificarComando
        state "Identificar Comando:<br/>Enqueue ou Dequeue" as IdentificarComando
    }

    OperacaoFila --> ProcessarEnqueue : Comando Enqueue<br/>(Nova Requisição)
    OperacaoFila --> ProcessarDequeue : Comando Dequeue<br/>(Atendimento de Requisição)

    state "Processamento de Enqueue" as ProcessarEnqueue {
        [*] --> AlocarNoRequisicao
        state "Instanciar Nó da Requisição<br/>na Memória Heap" as AlocarNoRequisicao
        state "Acoplar Nó ao Fim<br/>da Fila Encadeada" as AcoplarFim
        state "Atualizar Ponteiro Tail<br/>e Incrementar Tamanho" as AtualizarTail
        AlocarNoRequisicao --> AcoplarFim
        AcoplarFim --> AtualizarTail
    }

    state "Processamento de Dequeue" as ProcessarDequeue {
        [*] --> VerificarFilaVazia
        state "Checar se Ponteiro Head<br/>está Nulo (Fila Vazia)" as VerificarFilaVazia
    }

    ProcessarDequeue --> TratarFilaVazia : Head == null<br/>(Fila Sem Elementos)
    ProcessarDequeue --> DesenfileirarElemento : Head != null<br/>(Fila com Requisições)

    state "Tratar Fila Vazia" as TratarFilaVazia {
        [*] --> LancarEmptyQueueException
        state "Disparar Exceção<br/>EmptyQueueException" as LancarEmptyQueueException
        state "Prevenir Corrupção<br/>de Ponteiros" as PrevenirCorrupcao
        LancarEmptyQueueException --> PrevenirCorrupcao
    }

    state "Desenfileirar com Sucesso" as DesenfileirarElemento {
        [*] --> ObterPrimeiroNo
        state "Obter Objeto do Nó Head<br/>(Ordem de Chegada)" as ObterPrimeiroNo
        state "Avançar Head para Próximo Nó<br/>e Decrementar Tamanho" as AvancarHead
        state "Retornar Requisição<br/>para o Ciclo de Alocação" as RetornarReq
        ObterPrimeiroNo --> AvancarHead
        AvancarHead --> RetornarReq
    }

    ProcessarEnqueue --> [*]
    TratarFilaVazia --> [*]
    DesenfileirarElemento --> [*]
```

---

<a id="aedus02"></a>
### AEDUS02 — Estrutura de Lista para Armazenamento Geral de Bolsas no Estoque
* **Cenário Positivo:** Inserção encadeada de bolsas em tempo dinâmico e busca sequencial por ID em complexidade linear $O(n)$.
* **Cenário Negativo:** Remoção de ID inexistente percorre toda a lista e retorna `false` sem quebrar os encadeamentos existentes.

```mermaid
stateDiagram-v2
    [*] --> OperacaoListaEstoque

    state "Operação na Lista Encadeada" as OperacaoListaEstoque {
        [*] --> SelecionarAcao
        state "Selecionar Operação:<br/>Inserir, Buscar ou Remover" as SelecionarAcao
    }

    OperacaoListaEstoque --> InserirBolsa : Inserir Nova Bolsa
    OperacaoListaEstoque --> BuscarBolsa : Buscar por ID (O(n))
    OperacaoListaEstoque --> RemoverBolsa : Remover Bolsa por ID

    state "Inserção Dinâmica" as InserirBolsa {
        [*] --> CriarNoBolsa
        state "Criar Nó com ID e Dados<br/>da Bolsa Válida" as CriarNoBolsa
        state "Inserir Nó na Lista<br/>e Atualizar Referências" as InserirNo
        state "Confirmar Inserção em O(1)<br/>no Início/Fim" as ConfirmaInsercao
        CriarNoBolsa --> InserirNo
        InserirNo --> ConfirmaInsercao
    }

    state "Busca Sequencial O(n)" as BuscarBolsa {
        [*] --> PercorrerNos
        state "Percorrer Nós Sequencialmente<br/>a partir do Head" as PercorrerNos
        state "Comparar ID do Nó Atual<br/>com o ID Solicitado" as CompararID
        state "Retornar Nó Encontrado<br/>ou null se Inexistente" as RetornarBusca
        PercorrerNos --> CompararID
        CompararID --> RetornarBusca
    }

    state "Remoção de Bolsa" as RemoverBolsa {
        [*] --> LocalizarNoRemocao
        state "Buscar Nó Alvo e<br/>Nó Anterior na Lista" as LocalizarNoRemocao
    }

    RemoverBolsa --> RemocaoSucesso : ID Encontrado na Lista
    RemoverBolsa --> FalhaRemocao : ID Inexistente (ex: BAG-000)

    state "Falha de Remoção" as FalhaRemocao {
        [*] --> RetornarFalseRemocao
        state "Retornar false / ElementNotFound<br/>Preservando Integridade da Lista" as RetornarFalseRemocao
    }

    state "Desencadeamento de Nó" as RemocaoSucesso {
        [*] --> RelinkPonteiros
        state "Reencadear Ponteiro Anterior<br/>direto para o Próximo Nó" as RelinkPonteiros
        state "Liberar Referência do Nó<br/>para Coleta de Lixo" as LiberarNo
        RelinkPonteiros --> LiberarNo
    }

    InserirBolsa --> [*]
    BuscarBolsa --> [*]
    FalhaRemocao --> [*]
    RemocaoSucesso --> [*]
```

---

<a id="aedus03"></a>
### AEDUS03 — Pilha de Histórico e Reversão de Operações de Estoque (Undo Log)
* **Cenário Positivo:** Empilhamento de transição de estado (`push`) e desempilhamento (`pop`) revertendo a bolsa ao status anterior.
* **Cenário Negativo:** Tentativa de executar `undo` com a pilha vazia lança `EmptyStackException`.

```mermaid
stateDiagram-v2
    [*] --> OperacaoPilhaHistorico

    state "Operação na Pilha LIFO" as OperacaoPilhaHistorico {
        [*] --> SelecionarAcaoPilha
        state "Identificar Comando:<br/>Push Evento ou Pop Undo" as SelecionarAcaoPilha
    }

    OperacaoPilhaHistorico --> PushEvento : Evento de Alteração<br/>de Estado
    OperacaoPilhaHistorico --> PopUndo : Solicitação de Reversão<br/>(Comando Undo)

    state "Push de Transação" as PushEvento {
        [*] --> CriarObjetoEvento
        state "Encapsular Evento com<br/>Estado Anterior e Atual" as CriarObjetoEvento
        state "Empilhar Nó no Topo<br/>da Pilha Encadeada" as EmpilharNo
        state "Atualizar Ponteiro Top<br/>em Complexidade O(1)" as AtualizarTop
        CriarObjetoEvento --> EmpilharNo
        EmpilharNo --> AtualizarTop
    }

    state "Pop de Reversão (Undo)" as PopUndo {
        [*] --> ChecarPilhaVazia
        state "Checar se Top == null<br/>(Pilha sem Histórico)" as ChecarPilhaVazia
    }

    PopUndo --> PilhaVaziaErro : Top == null<br/>(Sem Operações Anteriores)
    PopUndo --> ReverterEstadoSucesso : Top != null<br/>(Evento Desempilhado)

    state "Tratar Pilha Vazia" as PilhaVaziaErro {
        [*] --> LancarEmptyStackException
        state "Disparar Exceção<br/>EmptyStackException" as LancarEmptyStackException
        state "Notificar Ausência<br/>de Ações para Desfazer" as NotificarSemUndo
        LancarEmptyStackException --> NotificarSemUndo
    }

    state "Restaurar Estado Anterior" as ReverterEstadoSucesso {
        [*] --> DesempilharEvento
        state "Extrair Objeto do Topo<br/>e Atualizar Ponteiro Top" as DesempilharEvento
        state "Restabelecer Status Anterior<br/>da Bolsa no Estoque" as RestaurarStatus
        state "Confirmar Reversão<br/>com Sucesso no Estoque" as ConfirmarReversao
        DesempilharEvento --> RestaurarStatus
        RestaurarStatus --> ConfirmarReversao
    }

    PushEvento --> [*]
    PilhaVaziaErro --> [*]
    ReverterEstadoSucesso --> [*]
```

---

## AED — Unidade 2: Algoritmos Avançados e Otimização

---

<a id="aedus04"></a>
### AEDUS04 — Roteirização e Caminho Mínimo por Grafo (Dijkstra)
* **Cenário Positivo:** Algoritmo de Dijkstra relaxa arestas ponderadas por tempo e encontra a rota de menor custo dentro da janela térmica.
* **Cenário Negativo:** Tempo acumulado excede a janela máxima da cadeia fria, sinalizando inviabilidade logística.

```mermaid
stateDiagram-v2
    [*] --> IniciarDijkstra

    state "Execução Algoritmo Dijkstra" as IniciarDijkstra {
        [*] --> InicializarDistancias
        state "Definir Distância Origem = 0<br/>e Outros Nós = Infinito" as InicializarDistancias
        state "Inserir Vértices na Fila<br/>de Prioridade (Min-Heap)" as InserirMinHeap
        state "Relaxar Arestas Ponderadas<br/>por Tempo em Minutos" as RelaxarArestas
        InicializarDistancias --> InserirMinHeap
        InserirMinHeap --> RelaxarArestas
    }

    IniciarDijkstra --> AvaliarViabilidadeLogistica

    state "Avaliação de Viabilidade" as AvaliarViabilidadeLogistica {
        [*] --> ObterMenorTempoAcumulado
        state "Comparar Tempo do Caminho<br/>vs Janela Limite da Cadeia Fria" as ObterMenorTempoAcumulado
    }

    AvaliarViabilidadeLogistica --> RotaInvalidaTempo : Tempo Calculado ><br/>Janela Máxima (ex: 85m > 60m)
    AvaliarViabilidadeLogistica --> RotaAprovada : Tempo Calculado <=<br/>Janela da Cadeia Fria

    state "Rejeição por Janela Excedida" as RotaInvalidaTempo {
        [*] --> SinalizarInviabilidade
        state "Sinalizar Inviabilidade Térmica<br/>e Abortar Despacho" as SinalizarInviabilidade
    }

    state "Retorno de Rota Ótima" as RotaAprovada {
        [*] --> MontarSequenciaVertices
        state "Reconstruir Caminho por Antecessores<br/>e Retornar Vetor de Vértices" as MontarSequenciaVertices
        state "Disponibilizar Tempo Total Estimado<br/>ao Módulo de Transporte" as EnviarDadosLogistica
        MontarSequenciaVertices --> EnviarDadosLogistica
    }

    RotaInvalidaTempo --> [*]
    RotaAprovada --> [*]
```

---

<a id="aedus05"></a>
### AEDUS05 — Priorização de Validade por FEFO (Heap / Fila de Prioridade)
* **Cenário Positivo:** Fila de prioridade (Min-Heap) mantém a bolsa com data de validade mais próxima no topo ($O(1)$ para remoção).
* **Cenário Negativo:** Bolsas com validade expirada são descartadas antes da inserção na árvore de prioridades.

```mermaid
stateDiagram-v2
    [*] --> ReceberLoteBolsas

    state "Filtragem e Inserção FEFO" as ReceberLoteBolsas {
        [*] --> IterarBolsas
        state "Iterar Bolsas Compatíveis<br/>Recebidas do Estoque" as IterarBolsas
        state "Comparar ExpirationDate<br/>com a Data Atual" as ChecarVencidas
        IterarBolsas --> ChecarVencidas
    }

    ReceberLoteBolsas --> DescartarVencida : expirationDate <=<br/>dataAtual (Bolsa Expirada)
    ReceberLoteBolsas --> InserirHeap : expirationDate ><br/>dataAtual (Bolsa Apta)

    state "Descarte Automático" as DescartarVencida {
        [*] --> IgnorarBolsa
        state "Descartar Bolsa do Fluxo<br/>sem Inserir no Heap" as IgnorarBolsa
    }

    state "Inserção no Min-Heap FEFO" as InserirHeap {
        [*] --> InserirNoHeap
        state "Inserir Bolsa na Estrutura<br/>Prioritária (Min-Heap / Lista Ordenada)" as InserirNoHeap
        state "Executar Heapify Up / Inserção<br/>Ordenada por Menor Validade" as HeapifyUp
        state "Posicionar Menor Validade<br/>no Topo (Head) da Fila" as TopoPrioridade
        InserirNoHeap --> HeapifyUp
        HeapifyUp --> TopoPrioridade
    }

    DescartarVencida --> [*]
    InserirHeap --> [*]
```

---

<a id="aedus06"></a>
### AEDUS06 — Indexação de Estoque por Tabela Hash
* **Cenário Positivo:** Consulta direta à tabela hash pela chave composta `Tipo_Rh_Componente` retorna o bucket de bolsas em tempo médio $O(1)$.
* **Cenário Negativo:** Colisões de chave são resolvidas por encadeamento separado (*separate chaining*) mantendo a integridade.

```mermaid
stateDiagram-v2
    [*] --> ReceberConsultaEstoque

    state "Cálculo de Hashing" as ReceberConsultaEstoque {
        [*] --> GerarChaveCombinada
        state "Gerar Chave Composta:<br/>Tipo + Rh + Componente" as GerarChaveCombinada
        state "Calcular Índice do Bucket:<br/>hash(chave) % Capacidade" as CalcularIndice
        GerarChaveCombinada --> CalcularIndice
    }

    ReceberConsultaEstoque --> AcessarBucketDireto

    state "Acesso ao Bucket em O(1)" as AcessarBucketDireto {
        [*] --> VerificarColisoes
        state "Verificar Lista Encadeada<br/>no Bucket Selecionado" as VerificarColisoes
    }

    AcessarBucketDireto --> BucketVazio : Bucket Vazio / Sem Bolsas
    AcessarBucketDireto --> TratarColisaoOuSucesso : Elementos Presentes no Bucket

    state "Tratamento de Bucket Vazio" as BucketVazio {
        [*] --> RetornarListaVazia
        state "Retornar Lista Vazia em O(1)<br/>sem Percorrer Outros Buckets" as RetornarListaVazia
    }

    state "Resolução por Encadeamento" as TratarColisaoOuSucesso {
        [*] --> PercorrerSublistaBucket
        state "Percorrer Apenas os Elementos<br/>Colidentes (Separate Chaining)" as PercorrerSublistaBucket
        state "Retornar Sublista de Bolsas<br/>da Categoria Especificada" as RetornarSublista
        PercorrerSublistaBucket --> RetornarSublista
    }

    BucketVazio --> [*]
    TratarColisaoOuSucesso --> [*]
```

---

<a id="aedus07"></a>
### AEDUS07 — Matriz de Compatibilidade Sanguínea ABO/Rh
* **Cenário Positivo:** Acesso à célula bidimensional `matrix[linhaReceptor][colunaDoador]` valida a transfusão em tempo estrito $O(1)$.
* **Cenário Negativo:** Cruzamento incompatível (ex: Receptor O- com Doador A+) retorna `false` e bloqueia a alocação.

```mermaid
stateDiagram-v2
    [*] --> ReceberConsultaCompatibilidade

    state "Mapeamento na Matriz Estática" as ReceberConsultaCompatibilidade {
        [*] --> MapearIndices
        state "Mapear Receptor para Índice Linha [0..7]<br/>e Doador para Índice Coluna [0..7]" as MapearIndices
        state "Acessar Celula da Matriz:<br/>matrix[linhaReceptor][colunaDoador]" as AcessarMatriz
        MapearIndices --> AcessarMatriz
    }

    ReceberConsultaCompatibilidade --> AvaliarCompatibilidade

    state "Avaliação em Tempo O(1)" as AvaliarCompatibilidade {
        [*] --> LerValorBooleano
        state "Obter Resposta Booleana<br/>Direta da Matriz" as LerValorBooleano
    }

    AvaliarCompatibilidade --> CompativelSucesso : matrix[i][j] == true<br/>(Sangue Compatível)
    AvaliarCompatibilidade --> IncompativelRejeicao : matrix[i][j] == false<br/>(Sangue Incompatível)

    state "Avançar para Alocação" as CompativelSucesso {
        [*] --> LiberarParaFEFO
        state "Retornar true e Liberar Bolsa<br/>para a Etapa de FEFO" as LiberarParaFEFO
    }

    state "Bloqueio Biológico" as IncompativelRejeicao {
        [*] --> BloquearAlocacao
        state "Retornar false e Impedir Alocação<br/>de Sangue Incompatível" as BloquearAlocacao
    }

    CompativelSucesso --> [*]
    IncompativelRejeicao --> [*]
```

---

<a id="aedus08"></a>
### AEDUS08 — Ordenação por MergeSort/QuickSort para Relatório de Validades
* **Cenário Positivo:** Algoritmo divide recursivamente o vetor de bolsas e realiza a intercalação ordenada em tempo assintótico $O(n \log n)$.
* **Cenário Negativo:** Conjunto com datas de validade repetidas preserva a ordem relativa original (estabilidade do MergeSort).

```mermaid
stateDiagram-v2
    [*] --> ReceberLoteDesordenado

    state "Divisão e Conquista (MergeSort)" as ReceberLoteDesordenado {
        [*] --> DividirVetor
        state "Dividir Vetor Recursivamente<br/>ao Meio até Subvetores Unitários" as DividirVetor
        state "Intercalar Subvetores Ordenados<br/>Comparando ExpirationDate" as IntercalarSubvetores
        DividirVetor --> IntercalarSubvetores
    }

    ReceberLoteDesordenado --> AvaliarEstabilidadeEComplexidade

    state "Garantia Algorítmica" as AvaliarEstabilidadeEComplexidade {
        [*] --> ValidarComplexidade
        state "Garantir Complexidade O(n log n)<br/>em Todos os Cenários" as ValidarComplexidade
        state "Preservar Ordem Relativa de Bolsas<br/>com Datas Iguais (Estabilidade)" as PreservarOrdem
        ValidarComplexidade --> PreservarOrdem
    }

    AvaliarEstabilidadeEComplexidade --> RetornarVetorOrdenado

    state "Vetor Totalmente Ordenado" as RetornarVetorOrdenado {
        [*] --> EntregarRelatorio
        state "Retornar Vetor de Bolsas Ordenado<br/>da Data Mais Próxima para a Distante" as EntregarRelatorio
    }

    RetornarVetorOrdenado --> [*]
```

---

<a id="aedus09"></a>
### AEDUS09 — Busca Binária em Vetor Estático de Hospitais Indexados
* **Cenário Positivo:** Divisão sucessiva do intervalo de busca reduz o espaço para localizar o hospital em tempo logarítmico $O(\log n)$.
* **Cenário Negativo:** ID inexistente esgota o intervalo (`inicio > fim`) e retorna `-1` ou dispara `EntityNotFoundException`.

```mermaid
stateDiagram-v2
    [*] --> IniciarBuscaBinaria

    state "Execução de Busca Binária" as IniciarBuscaBinaria {
        [*] --> DefinirLimites
        state "Definir Ponteiros: inicio = 0<br/>e fim = tamanho - 1" as DefinirLimites
        state "Calcular Meio: meio = (inicio + fim) / 2<br/>e Comparar hospitalId" as CompararMeio
        DefinirLimites --> CompararMeio
    }

    IniciarBuscaBinaria --> IDEncontrado : vetor[meio].id == targetId
    IniciarBuscaBinaria --> AjustarIntervalo : vetor[meio].id != targetId

    state "Ajuste de Intervalo O(log n)" as AjustarIntervalo {
        [*] --> AtualizarLimites
        state "Se target < meio: fim = meio - 1<br/>Se target > meio: inicio = meio + 1" as AtualizarLimites
    }

    AjustarIntervalo --> IniciarBuscaBinaria : inicio <= fim
    AjustarIntervalo --> NaoEncontrado : inicio > fim<br/>(Intervalo Esgotado)

    state "ID Localizado com Sucesso" as IDEncontrado {
        [*] --> RetornarHospital
        state "Retornar Dados da Entidade<br/>em no Máximo ~9 Comparações" as RetornarHospital
    }

    state "Tratar ID Inexistente" as NaoEncontrado {
        [*] --> DispararNotFound
        state "Retornar -1 ou Disparar<br/>EntityNotFoundException" as DispararNotFound
    }

    IDEncontrado --> [*]
    NaoEncontrado --> [*]
```

---

<a id="aedus10"></a>
### AEDUS10 — Buffer Circular em Memória para Leitura de Telemetria
* **Cenário Positivo:** Ingestão contínua com ponteiros `head` e `tail` reaproveitando posições de memória via operação módulo (`tail = (tail + 1) % size`).
* **Cenário Negativo:** Buffer totalmente preenchido sem leitura ativa rejeita novas entradas evitando corrupção de memória.

```mermaid
stateDiagram-v2
    [*] --> ReceberTelemetriaBuffer

    state "Verificação de Capacidade" as ReceberTelemetriaBuffer {
        [*] --> ChecarOcupacao
        state "Verificar Contagem Atual<br/>vs Capacidade Fixa (ex: 100)" as ChecarOcupacao
    }

    ReceberTelemetriaBuffer --> BufferCheio : Contagem == Capacidade Máxima<br/>(100% Preenchido)
    ReceberTelemetriaBuffer --> InserirPacote : Contagem < Capacidade Máxima<br/>(Espaço Disponível)

    state "Tratamento de Buffer Cheio" as BufferCheio {
        [*] --> DispararOverflow
        state "Bloquear Inserção ou Disparar<br/>BufferOverflowException" as DispararOverflow
        state "Preservar Leituras Pendentes<br/>sem Corromper Ponteiros" as PreservarPendentes
        DispararOverflow --> PreservarPendentes
    }

    state "Gravação com Wrap-Around" as InserirPacote {
        [*] --> GravarNoIndiceTail
        state "Gravar Pacote na Posição<br/>array[tail]" as GravarNoIndiceTail
        state "Avançar Ponteiro Circular:<br/>tail = (tail + 1) % Capacidade" as AvancarTail
        state "Consumidor Lê Head:<br/>head = (head + 1) % Capacidade" as LerHead
        GravarNoIndiceTail --> AvancarTail
        AvancarTail --> LerHead
    }

    BufferCheio --> [*]
    InserirPacote --> [*]
```

---

# 3. Estatística e Probabilidade (EST)

## EST — Unidade 1: Análise Descritiva e Painel Inicial

---

<a id="estus01"></a>
### ESTUS01 — Análise Descritiva do Estoque por Tipo Sanguíneo e Componente
* **Cenário Positivo:** Totalização e cálculo percentual relativo de cada tipo/componente no estoque ativo.
* **Cenário Negativo:** Estoque vazio totaliza zero sem gerar divisão por zero (`ArithmeticException`).

```mermaid
stateDiagram-v2
    [*] --> RequisitarAnaliseEstoque

    state "Cálculo de Proporções" as RequisitarAnaliseEstoque {
        [*] --> TotalizarEntradas
        state "Totalizar Quantidade Total<br/>de Bolsas no Banco" as TotalizarEntradas
        state "Agrupar por Tipo Sanguíneo<br/>e Componente" as AgruparTipos
        TotalizarEntradas --> AgruparTipos
    }

    RequisitarAnaliseEstoque --> EstoqueVazio : Total de Bolsas == 0
    RequisitarAnaliseEstoque --> CalcularFrequencias : Total de Bolsas > 0

    state "Tratar Divisão por Zero" as EstoqueVazio {
        [*] --> EvitarArithmeticException
        state "Prevenir Divisão por Zero<br/>(ArithmeticException)" as EvitarArithmeticException
        state "Retornar JSON Válido<br/>com Frequências 0.0%" as RetornarZeroJson
        EvitarArithmeticException --> RetornarZeroJson
    }

    state "Consolidar Estatística Descritiva" as CalcularFrequencias {
        [*] --> CalcularPercentuais
        state "Calcular Proporção Relativa (%)<br/>de Cada Categoria" as CalcularPercentuais
        state "Consolidar Totais por Tipo<br/>(ex: 40% O+, 10% AB-)" as ConsolidarTotais
        CalcularPercentuais --> ConsolidarTotais
    }

    EstoqueVazio --> [*]
    CalcularFrequencias --> [*]
```

---

<a id="estus02"></a>
### ESTUS02 — Métricas de Tendência Central e Dispersão para Demanda
* **Cenário Positivo:** Cálculo automatizado de média, mediana, variância e desvio padrão das solicitações por hospital.
* **Cenário Negativo:** Amostra com apenas uma requisição ($n=1$) trata $n-1=0$, definindo desvio padrão igual a zero com aviso.

```mermaid
stateDiagram-v2
    [*] --> ObterHistoricoDemanda

    state "Verificação Amostral" as ObterHistoricoDemanda {
        [*] --> ContarAmostras
        state "Contar Número de Requisições (n)<br/>no Período Selecionado" as ContarAmostras
    }

    ObterHistoricoDemanda --> AmostraUnitaria : n <= 1<br/>(Amostra Insuficiente)
    ObterHistoricoDemanda --> CalcularEstatisticas : n >= 2<br/>(Amostra Válida)

    state "Tratamento de Amostra Unitária" as AmostraUnitaria {
        [*] --> DefinirGrausLiberdade
        state "Tratar Denominador n - 1 = 0<br/>Definindo Desvio Padrão = 0" as DefinirGrausLiberdade
        state "Notificar Alerta:<br/>Amostra Insuficiente para Dispersão" as NotificarAmostra
        DefinirGrausLiberdade --> NotificarAmostra
    }

    state "Cálculo de Média, Mediana e Desvio" as CalcularEstatisticas {
        [*] --> CalcularMediaMediana
        state "Calcular Média Aritmética<br/>e Mediana dos Volumes" as CalcularMediaMediana
        state "Calcular Variância e Desvio Padrão<br/>Populacional / Amostral" as CalcularDesvio
        state "Retornar Relatório Estatístico<br/>Consolidado (ex: Média=20, DP=8.16)" as RetornarRelatorio
        CalcularMediaMediana --> CalcularDesvio
        CalcularDesvio --> RetornarRelatorio
    }

    AmostraUnitaria --> [*]
    CalcularEstatisticas --> [*]
```

---

<a id="estus03"></a>
### ESTUS03 — Análise de Tempos de Atendimento e Entrega Logística
* **Cenário Positivo:** Extração de deltas de tempo (emissão até entrega) calculando mínimo, máximo, média e desvio padrão.
* **Cenário Negativo:** Registros com timestamp de término nulo são descartados sem afetar o cálculo das entregas concluídas.

```mermaid
stateDiagram-v2
    [*] --> CarregarEntregasFinalizadas

    state "Filtragem de Dados Válidos" as CarregarEntregasFinalizadas {
        [*] --> FiltrarRegistros
        state "Percorrer Entregas e Identificar<br/>Timestamps Nulos ou Corrompidos" as FiltrarRegistros
    }

    CarregarEntregasFinalizadas --> IgnorarRegistrosNulos : Registros com Datas Ausentes
    CarregarEntregasFinalizadas --> ProcessarMetricasTempo : Registros Válidos com Início/Fim

    state "Tratamento de Dados Incompletos" as IgnorarRegistrosNulos {
        [*] --> DescartarNulos
        state "Descartar Linhas Incompletas<br/>sem Afetar o Cálculo Geral" as DescartarNulos
    }

    state "Cálculo de Tempos Operacionais" as ProcessarMetricasTempo {
        [*] --> ExtrairIntervalos
        state "Calcular Delta de Tempo<br/>(Fim - Início) em Minutos" as ExtrairIntervalos
        state "Identificar Tempo Mínimo, Máximo,<br/>Médio e Desvio Padrão" as ConsolidarMetricas
        state "Exibir Indicadores no Painel<br/>(ex: Mín=20m, Máx=40m, Média=30m)" as RenderizarMetricas
        ExtrairIntervalos --> ConsolidarMetricas
        ConsolidarMetricas --> RenderizarMetricas
    }

    IgnorarRegistrosNulos --> ProcessarMetricasTempo
    ProcessarMetricasTempo --> [*]
```

---

## EST — Unidade 2: Análise Probabilística e Modelagem

---

<a id="estus04"></a>
### ESTUS04 — Análise Probabilística de Desabastecimento por Tipo Sanguíneo
* **Cenário Positivo:** Aplicação da distribuição de Poisson $P(Demanda > Estoque)$ alerta criticidade caso a probabilidade de ruptura supere 80%.
* **Cenário Negativo:** Estoque abundante com taxa de solicitação baixa calcula risco nulo e sinaliza estabilidade.

```mermaid
stateDiagram-v2
    [*] --> IniciarCalculoRisco

    state "Modelagem Probabilística" as IniciarCalculoRisco {
        [*] --> CruzarTaxaDemanda
        state "Obter Demanda Média Diária (λ)<br/>e Saldo Atual de Estoque (k)" as CruzarTaxaDemanda
        state "Calcular Probabilidade de Poisson:<br/>P(Demanda > Estoque)" as CalcularPoisson
        CruzarTaxaDemanda --> CalcularPoisson
    }

    IniciarCalculoRisco --> AlertaCriticoFalta : P(Demanda > Estoque) > 80%<br/>(Estoque Crítico)
    IniciarCalculoRisco --> AbastecimentoSeguro : P(Demanda > Estoque) ≈ 0%<br/>(Estoque Abundante)

    state "Emissão de Alerta Crítico" as AlertaCriticoFalta {
        [*] --> DispararAlertaPainel
        state "Sinalizar Risco Alto (>80%)<br/>para o Tipo Sanguíneo no Painel" as DispararAlertaPainel
        state "Recomendar Abertura Imediata<br/>de Campanha de Captação" as RecomendarCampanha
        DispararAlertaPainel --> RecomendarCampanha
    }

    state "Status de Abastecimento Seguro" as AbastecimentoSeguro {
        [*] --> RegistrarStatusSeguro
        state "Indicar Probabilidade Nula de Falta<br/>e Status Operacional Estável" as RegistrarStatusSeguro
    }

    AlertaCriticoFalta --> [*]
    AbastecimentoSeguro --> [*]
```

---

<a id="estus05"></a>
### ESTUS05 — Cálculo da Taxa de Descarte por Vencimento de Validade
* **Cenário Positivo:** Razão percentual $(Vencidas / Entradas) \times 100$ reflete a eficiência do método FEFO.
* **Cenário Negativo:** Período sem bolsas descartadas registra taxa 0.0% sem inconsistências.

```mermaid
stateDiagram-v2
    [*] --> IniciarCalculoDescarte

    state "Contabilização do Período" as IniciarCalculoDescarte {
        [*] --> ContarBolsasPeriodo
        state "Contar Total de Entradas (E)<br/>e Total de Bolsas Vencidas (V)" as ContarBolsasPeriodo
    }

    IniciarCalculoDescarte --> SemDescartes : V == 0 (0 Vencimentos)
    IniciarCalculoDescarte --> CalcularTaxaPercentual : V > 0 (Houve Descartes)

    state "Eficiência Máxima (0%)" as SemDescartes {
        [*] --> RetornarZeroPorcento
        state "Registrar Taxa de Descarte = 0.0%<br/>Atestando Eficiência Máxima FEFO" as RetornarZeroPorcento
    }

    state "Cálculo da Taxa de Perda" as CalcularTaxaPercentual {
        [*] --> AplicarFormula
        state "Aplicar Fórmula de Perda:<br/>Taxa = (V / E) * 100" as AplicarFormula
        state "Exibir Taxa Percentual no Relatório<br/>(ex: 10 vencidas em 200 = 5.0%)" as ExibirRelatorio
        AplicarFormula --> ExibirRelatorio
    }

    SemDescartes --> [*]
    CalcularTaxaPercentual --> [*]
```

---

<a id="estus06"></a>
### ESTUS06 — Previsão Simples de Demanda por Média Móvel / Regressão
* **Cenário Positivo:** Projeção por Média Móvel dos últimos períodos estima o consumo de bolsas para o próximo dia.
* **Cenário Negativo:** Histórico com menos de dois dias de registros emite aviso de dados insuficientes.

```mermaid
stateDiagram-v2
    [*] --> AvaliarHistoricoConsumo

    state "Checagem de Dados Históricos" as AvaliarHistoricoConsumo {
        [*] --> ContarDiasHistorico
        state "Verificar Dias Consecutivos<br/>Registrados no Banco" as ContarDiasHistorico
    }

    AvaliarHistoricoConsumo --> DadosInsuficientes : Histórico < 2 Dias
    AvaliarHistoricoConsumo --> ProjetarDemanda : Histórico >= 3 Dias

    state "Tratamento de Dados Insuficientes" as DadosInsuficientes {
        [*] --> BloquearProjecao
        state "Emitir Alerta: Dados Insuficientes<br/>para Projeção Confiável" as BloquearProjecao
    }

    state "Cálculo de Tendência Futura" as ProjetarDemanda {
        [*] --> AplicarMediaMovel
        state "Calcular Média Móvel / Regressão<br/>Linear dos Últimos Dias" as AplicarMediaMovel
        state "Projetar Demanda Estimada<br/>para o Próximo Dia (ex: 12 bolsas)" as ExibirProjecao
        AplicarMediaMovel --> ExibirProjecao
    }

    DadosInsuficientes --> [*]
    ProjetarDemanda --> [*]
```

---

<a id="estus07"></a>
### ESTUS07 — Painel Consolidado de Indicadores e Integração REST
* **Cenário Positivo:** Requisição GET unifica os indicadores estatísticos retornando payload JSON completo com HTTP 200 OK.
* **Cenário Negativo:** Indisponibilidade de tabelas de histórico responde com dados em cache ou HTTP 503 Service Unavailable estruturado.

```mermaid
stateDiagram-v2
    [*] --> ReceberGetSummaryREST

    state "Agregação de Indicadores" as ReceberGetSummaryREST {
        [*] --> ConsultarModulosEstatisticos
        state "Chamar Cálculos de Estoque, Descarte,<br/>Probabilidade e Demanda" as ConsultarModulosEstatisticos
    }

    ReceberGetSummaryREST --> FalhaBancoHistórico : Tabela Indisponível / Timeout
    ReceberGetSummaryREST --> ConsolidarPayloadSucesso : Serviços Estatísticos Operacionais

    state "Tratamento de Falha Temporária" as FalhaBancoHistórico {
        [*] --> RecuperarCacheOu503
        state "Utilizar Dados do Último Cache Válido<br/>ou Retornar HTTP 503 Estruturado" as RecuperarCacheOu503
    }

    state "Montagem do Payload JSON" as ConsolidarPayloadSucesso {
        [*] --> GerarNosJSON
        state "Montar Estrutura JSON com Nós:<br/>tendencia, dispersao, risco, descarte" as GerarNosJSON
        state "Retornar HTTP 200 OK<br/>com Payload Consolidado" as Retornar200OK
        GerarNosJSON --> Retornar200OK
    }

    FalhaBancoHistórico --> [*]
    ConsolidarPayloadSucesso --> [*]
```

---

# 4. Infraestrutura de Software (SO)

## SO — Unidade 1: CI/CD, Deploy Inicial e Concorrência

---

<a id="sous01"></a>
### SOUS01 — Esteira de Integração e Entrega Contínua (Pipeline CI/CD)
**Implementação atual.** A CI do backend roda em pushes e em pull requests para `main` ou `develop`. Os testes usam JDK 21, Maven e PostgreSQL 16. Após um push validado na `main`, o workflow publica a imagem da API no GHCR. A publicação da demo tem um workflow manual próprio.

```mermaid
flowchart TD
    Trigger["Push em qualquer branch ou PR para main/develop"] --> Build["JDK 21, PostgreSQL 16 e Maven verify"]
    Build --> Passed{"Verificação aprovada?"}
    Passed -->|"Não"| Failure["Registrar falha e enviar relatórios de teste"]
    Passed -->|"Sim"| Main{"Push na main?"}
    Main -->|"Sim"| Image["Publicar imagem Docker no GHCR por SHA"]
    Main -->|"Não"| Finish["Concluir a CI"]
```

[Workflow de CI do backend](../.github/workflows/ci-cd.yml)

---

<a id="sous02"></a>
### SOUS02 — Deploy Contínuo e Publicação da Aplicação em Nuvem
**Implementação atual.** A publicação no Lightsail é iniciada manualmente e usa os commits validados do frontend e do backend. A VM aplica a versão via Docker Compose, confere o `/readyz` interno, a resposta HTTPS da SPA e os serviços da stack. Se a ativação falhar, o script tenta reaplicar a versão anterior.

```mermaid
flowchart TD
    Start["Executar Deploy AWS Demo"] --> CI{"CI aprovada nos dois commits?"}
    CI -->|"Não"| Block["Encerrar antes de aplicar na VM"]
    CI -->|"Sim"| Package["Empacotar SPA, imagem da API e configuração"]
    Package --> Apply["Guardar pacote no S3 e aplicar na VM via Systems Manager"]
    Apply --> Verify{"Readiness, SPA e serviços OK?"}
    Verify -->|"Sim"| Record["Registrar versão ativa"]
    Verify -->|"Não"| Restore["Tentar reaplicar a versão anterior"]
```

[Arquitetura do deploy atual](../docs/arquitetura/diagramas/deploy-atual.md) · [Workflow de publicação](../.github/workflows/deploy-aws-demo.yml) · [Script de publicação](../deploy/lightsail/release.sh)

---

<a id="sous03"></a>
### SOUS03 — Processamento Concorrente Multi-Thread para Telemetria
* **Cenário Positivo:** Ingestão de pacotes simultâneos é delegada para pool de threads assíncronas (`@Async`/`ExecutorService`) respondendo 202 Accepted.
* **Cenário Negativo:** Saturação de threads aplica política de descarte/rejeição controlada sem travar o servidor principal.

```mermaid
stateDiagram-v2
    [*] --> RajadaTelemetriaRecebida

    state "Ingestão no Pool Concorrente" as RajadaTelemetriaRecebida {
        [*] --> AlocarNoThreadPool
        state "Receber Pacotes Simultâneos<br/>e Delegar ao ExecutorService" as AlocarNoThreadPool
    }

    RajadaTelemetriaRecebida --> FilaDeTrabalhoCheia : Fila Saturada sob Carga Extrema
    RajadaTelemetriaRecebida --> IngestaoParalelaSucesso : Threads Disponíveis no Pool

    state "Política de Rejeição / Sobrecarga" as FilaDeTrabalhoCheia {
        [*] --> AplicarCallerRuns
        state "Aplicar CallerRunsPolicy / Erro 429<br/>sem Congelar a Thread Tomcat" as AplicarCallerRuns
    }

    state "Processamento Assíncrono" as IngestaoParalelaSucesso {
        [*] --> ProcessarThreadsParalelas
        state "Executar Ingestão de GPS/Temperatura<br/>em Múltiplas Threads em Paralelo" as ProcessarThreadsParalelas
        state "Retornar HTTP 202 Accepted<br/>Instantaneamente ao Veículo" as Retornar202
        ProcessarThreadsParalelas --> Retornar202
    }

    FilaDeTrabalhoCheia --> [*]
    IngestaoParalelaSucesso --> [*]
```

---

## SO — Unidade 2: Arquitetura, Cenários e Sincronização

---

<a id="sous04"></a>
### SOUS04 — Sincronização e Prevenção de Condições de Corrida
* **Cenário Positivo:** Seção crítica com sincronização atômica (`ReentrantLock`) impede reservas simultâneas da mesma bolsa.
* **Cenário Negativo:** Threads concorrentes que chegam após o lock encontram a bolsa em estado `RESERVED` e recusam com segurança.

```mermaid
stateDiagram-v2
    [*] --> DisputaConcorrenteThreads

    state "Disputa de Trava Atômica" as DisputaConcorrenteThreads {
        [*] --> DisputarReentrantLock
        state "Múltiplas Threads Disputam Lock<br/>sobre o Recurso da Mesma Bolsa" as DisputarReentrantLock
    }

    DisputaConcorrenteThreads --> ThreadObtemLock : Trava Adquirida com Sucesso
    DisputaConcorrenteThreads --> ThreadBloqueada : Recurso Já em Uso por Outra Thread

    state "Execução em Seção Crítica" as ThreadObtemLock {
        [*] --> ExecutarMudancaEstado
        state "Alterar Status da Bolsa de Forma Atômica<br/>(AVAILABLE -> RESERVED)" as ExecutarMudancaEstado
        state "Liberar Trava (Lock) no Bloco Finally" as LiberarTrava
        ExecutarMudancaEstado --> LiberarTrava
    }

    state "Bloqueio e Validação de Estado" as ThreadBloqueada {
        [*] --> AguardarLiberacao
        state "Aguardar Liberação da Trava<br/>e Reavaliar Status da Bolsa" as AguardarLiberacao
        state "Detectar que Bolsa Não Está Mais AVAILABLE<br/>e Recusar Reserva com Segurança" as RecusarReserva
        AguardarLiberacao --> RecusarReserva
    }

    ThreadObtemLock --> [*]
    ThreadBloqueada --> [*]
```

---

<a id="sous05"></a>
### SOUS05 — Dimensionamento e Modelagem para Três Cenários de Carga
* **Cenário Positivo:** Dimensionamento de recursos (CPU, RAM, réplicas e banco) categorizado para Baixo, Moderado e Alto uso (10k req/min).
* **Cenário Negativo:** Cenário de baixo tráfego evita provisionamento superdimensionado (*over-engineering*).

```mermaid
stateDiagram-v2
    [*] --> AvaliarCenarioCarga

    state "Mapeamento de Demanda" as AvaliarCenarioCarga {
        [*] --> ClassificarVolume
        state "Identificar Perfil:<br/>Baixo, Moderado ou Alto (Emergência)" as ClassificarVolume
    }

    AvaliarCenarioCarga --> CenarioBaixo : Operação Local / Unidade Isolada
    AvaliarCenarioCarga --> CenarioModerado : Hemocentro Regional com Hospitais
    AvaliarCenarioCarga --> CenarioAlto : Rede Estadual sob Pico (10k req/min)

    state "Dimensionamento Baixo" as CenarioBaixo {
        [*] --> DimensionarMinimo
        state "Provisionar Recursos Mínimos Proporcionais<br/>Evitando Superdimensionamento (Over-engineering)" as DimensionarMinimo
    }

    state "Dimensionamento Moderado" as CenarioModerado {
        [*] --> DimensionarRegional
        state "Provisionar Instância Padrão de Aplicação<br/>com Banco Gerenciado e Cache" as DimensionarRegional
    }

    state "Dimensionamento Alto (Alta Disponibilidade)" as CenarioAlto {
        [*] --> DimensionarAltaCarga
        state "Adotar Load Balancer, Múltiplas Réplicas,<br/>Auto-Scaling e Réplicas de Leitura no BD" as DimensionarAltaCarga
        state "Garantir Zero Single Point of Failure (SPOF)" as GarantirZeroSPOF
        DimensionarAltaCarga --> GarantirZeroSPOF
    }

    CenarioBaixo --> [*]
    CenarioModerado --> [*]
    CenarioAlto --> [*]
```

---

<a id="sous06"></a>
### SOUS06 — Estimativa e Planilha de Orçamento da Infraestrutura em Nuvem
* **Cenário Positivo:** Levantamento de custos de instâncias, banco e tráfego com justificativa técnica e financeira para os 3 cenários.
* **Cenário Negativo:** Identificação de custos excessivos sugere instâncias reservadas ou serverless reduzindo custos em até 40%.

```mermaid
stateDiagram-v2
    [*] --> IniciarLevantamentoCustos

    state "Cálculo por Componente" as IniciarLevantamentoCustos {
        [*] --> PrecificarRecursos
        state "Quantificar Custos de vCPU/RAM,<br/>Banco Gerenciado, Armazenamento e Tráfego" as PrecificarRecursos
    }

    IniciarLevantamentoCustos --> IdentificarExtrapolacao : Precificação 100% On-Demand<br/>(Custo Excessivo)
    IniciarLevantamentoCustos --> ConsolidarOrcamento : Estratégia Híbrida / Instâncias Reservadas

    state "Otimização de Custos" as IdentificarExtrapolacao {
        [*] --> RecomendarReservas
        state "Identificar Alto Custo sob Demanda e Sugerir<br/>Instâncias Reservadas / Serverless (-40% Custo)" as RecomendarReservas
    }

    state "Planilha Consolidada" as ConsolidarOrcamento {
        [*] --> TotalizarPlanilha
        state "Gerar Planilha Discriminada Mensal e Anual<br/>para os 3 Cenários Simulados" as TotalizarPlanilha
    }

    IdentificarExtrapolacao --> ConsolidarOrcamento
    ConsolidarOrcamento --> [*]
```

---

<a id="sous07"></a>
### SOUS07 — Rollback Automatizado no Pipeline de Deploy
**Implementação atual.** Se a publicação falhar, o script tenta recuperar a versão que estava ativa. A equipe também pode iniciar **Rollback AWS Demo** para reaplicar a versão anterior registrada na VM. A operação preserva os volumes do Compose. A recuperação pode falhar, e migrações do banco seguem um ciclo próprio.

```mermaid
flowchart TD
    Deploy["Falha na ativação de uma nova versão"] --> Automatic["Tentar reaplicar a versão antes ativa"]
    Manual["Executar Rollback AWS Demo"] --> Previous["Tentar reaplicar a versão anterior registrada"]
    Automatic --> Check{"Verificações passaram?"}
    Previous --> Check
    Check -->|"Sim"| Healthy["Confirmar a versão recuperada"]
    Check -->|"Não, rollback manual"| Fallback["Tentar recuperar a versão que estava ativa e encerrar com falha"]
    Check -->|"Não, recuperação após deploy"| Failure["Registrar falha de recuperação"]
```

[Workflow de rollback](../.github/workflows/rollback.yml) · [Script de publicação e recuperação](../deploy/lightsail/release.sh)

---

# 5. Infraestrutura de Comunicação / Redes (RSD)

## RSD — Unidade 1: Topologia, Requisitos e Protocolos

---

<a id="rsdus01"></a>
### RSDUS01 — Projeto da Topologia de Rede da Hemorrede

**Cenário proposto.** O diagrama abaixo descreve uma topologia com VPN, enlaces móveis, broker e redundância. A demo usa [uma VM Lightsail com Caddy e Docker Compose](../docs/arquitetura/diagramas/deploy-atual.md).

* **Cenário Positivo:** Topologia conectando nós fixos (VPN/HTTPS) e móveis (4G/5G/Broker) com links de redundância e sem SPOF (*Single Point of Failure*).
* **Cenário Negativo:** Proposta sem redundância no enlace central é reprovada exigindo rota de failover.

```mermaid
stateDiagram-v2
    [*] --> AnalisarTopologiaProposta

    state "Mapeamento OSI / TCP-IP" as AnalisarTopologiaProposta {
        [*] --> MapearEnlaces
        state "Definir Enlaces Fixos (VPN/HTTPS)<br/>e Enlaces Móveis (4G/5G/Broker)" as MapearEnlaces
        state "Verificar Pontos de Borda e Roteamento" as ChecarPontosBorda
        MapearEnlaces --> ChecarPontosBorda
    }

    AnalisarTopologiaProposta --> PontoUnicoFalha : Hemocentro sem Link de Redundância<br/>(Single Point of Failure)
    AnalisarTopologiaProposta --> TopologiaAprovada : Arquitetura Resiliente com Failover

    state "Rejeição e Ajuste de Topologia" as PontoUnicoFalha {
        [*] --> ReprovarEExigirRedundancia
        state "Reprovar Proposta e Adicionar Link Secundário<br/>com Failover Automático" as ReprovarEExigirRedundancia
    }

    state "Topologia Homologada" as TopologiaAprovada {
        [*] --> DocumentarEndpoints
        state "Documentar Endpoints, Protocolos e Enlaces<br/>de Todas as Unidades Fixas e Móveis" as DocumentarEndpoints
    }

    PontoUnicoFalha --> [*]
    TopologiaAprovada --> [*]
```

---

<a id="rsdus02"></a>
### RSDUS02 — Mapeamento de Requisitos de Negócio em Requisitos Técnicos
* **Cenário Positivo:** Tradução das demandas operacionais (telemetria contínua, criticidade) em especificações de vazão, latência e criptografia TLS.
* **Cenário Negativo:** Ausência de requisitos para cenários rurais sinaliza pendência antes do desenho da rede.

```mermaid
stateDiagram-v2
    [*] --> ReceberDemandasDominio

    state "Tradução de Requisitos" as ReceberDemandasDominio {
        [*] --> MapearNecessidade
        state "Mapear Necessidade de Negócio<br/>(ex: Telemetria Contínua da Cadeia Fria)" as MapearNecessidade
        state "Especificar Métrica Técnica:<br/>Latência Máxima, Vazão e Criptografia" as EspecificarMetrica
        MapearNecessidade --> EspecificarMetrica
    }

    ReceberDemandasDominio --> LacunaTecnicaIdentificada : Cenário sem Requisito Técnico<br/>(ex: Área Rural sem 4G Estável)
    ReceberDemandasDominio --> MapeamentoConcluido : Requisitos Técnicos Mapeados

    state "Sinalização de Pendência" as LacunaTecnicaIdentificada {
        [*] --> BloquearAvancoTopologia
        state "Identificar Lacuna e Bloquear Avanço<br/>até Definição Técnica Adequada" as BloquearAvancoTopologia
    }

    state "Matriz de Requisitos Aprovada" as MapeamentoConcluido {
        [*] --> EntregarEspecificacaoTecnica
        state "Publicar Matriz de Requisitos de Rede<br/>para Suporte à Topologia e Protocolos" as EntregarEspecificacaoTecnica
    }

    LacunaTecnicaIdentificada --> [*]
    MapeamentoConcluido --> [*]
```

---

<a id="rsdus03"></a>
### RSDUS03 — Especificação dos Protocolos e Contratos de Telemetria

**Cenário proposto.** As referências a MQTT no diagrama fazem parte do desenho do backlog. Use o [README técnico](../README.md#transporte-e-entrega--poous09-e-poous11) para consultar os fluxos de transporte documentados na API.

* **Cenário Positivo:** Formato REST/JSON bem estruturado com latitude, longitude, temperatura e timestamp é aceito e responde 202 Accepted.
* **Cenário Negativo:** Payload corrompido ou com tipos incorretos é rejeitado na camada de transporte com HTTP 400 Bad Request.

```mermaid
stateDiagram-v2
    [*] --> ReceberPacoteTelemetria

    state "Validação de Contrato de API" as ReceberPacoteTelemetria {
        [*] --> ValidarHeadersEJSON
        state "Validar Cabeçalhos HTTP/MQTT<br/>e Esquema do Payload JSON" as ValidarHeadersEJSON
        state "Checar Campos: transportId, lat, long,<br/>temperatura (°C) e timestamp" as ChecarCamposJSON
        ValidarHeadersEJSON --> ChecarCamposJSON
    }

    ReceberPacoteTelemetria --> PayloadMalformatado : Campos Obrigatórios Ausentes<br/>ou Tipos Incompatíveis
    ReceberPacoteTelemetria --> ContratoValido : Payload JSON em Conformidade

    state "Rejeição de Contrato" as PayloadMalformatado {
        [*] --> Retornar400BadPayload
        state "Rejeitar Requisição no Gateway<br/>e Retornar HTTP 400 Bad Request" as Retornar400BadPayload
    }

    state "Ingestão Aceita" as ContratoValido {
        [*] --> DecodificarPayload
        state "Decodificar Dados e Repassar<br/>para a Camada de Aplicação" as DecodificarPayload
        state "Responder HTTP 202 Accepted<br/>ao Emulador do Veículo" as Retornar202Accepted
        DecodificarPayload --> Retornar202Accepted
    }

    PayloadMalformatado --> [*]
    ContratoValido --> [*]
```

---

## RSD — Unidade 2: Benchmarking, Painel de Rede e Implantação

---

<a id="rsdus04"></a>
### RSDUS04 — Benchmarking de Métricas de Rede (Latência, Vazão e Perda)
* **Cenário Positivo:** Teste de estresse com 50 req/s consolida latência média (<150ms) e perda de pacotes próxima de zero.
* **Cenário Negativo:** Teste com carga excessiva satura a banda e identifica o gargalo na camada de rede.

```mermaid
stateDiagram-v2
    [*] --> DispararBateriaBenchmarking

    state "Execução de Teste de Carga (k6/JMeter)" as DispararBateriaBenchmarking {
        [*] --> SimularRequisicoesRajada
        state "Simular Disparo Contínuo de Requisições<br/>(ex: 50 req/s até Carga de Sobrecarga)" as SimularRequisicoesRajada
        state "Coletar Métricas de RTT, Latência,<br/>Jitter e Perda de Pacotes" as ColetarMetricas
        SimularRequisicoesRajada --> ColetarMetricas
    }

    DispararBateriaBenchmarking --> SobrecargaIdentificada : Tráfego Excede Largura de Banda<br/>(Degradação Severa de RTT)
    DispararBateriaBenchmarking --> DesempenhoNormalAprovado : Métricas dentro dos Limites SLA

    state "Identificação de Gargalo" as SobrecargaIdentificada {
        [*] --> RegistrarElevacaoLatencia
        state "Identificar Ponto de Estrangulamento<br/>na Camada de Transporte/Rede" as RegistrarElevacaoLatencia
    }

    state "Relatório de Benchmarking Homologado" as DesempenhoNormalAprovado {
        [*] --> ConsolidarMetricasRede
        state "Consolidar Latência Média (<150ms),<br/>Vazão Total e Perda Próxima de 0%" as ConsolidarMetricasRede
    }

    SobrecargaIdentificada --> [*]
    DesempenhoNormalAprovado --> [*]
```

---

<a id="rsdus05"></a>
### RSDUS05 — Monitoramento das Taxas de Erro HTTP (4xx e 5xx)

**Cenário de aceite proposto.** O limiar de 503 e a notificação abaixo são requisitos do cenário. Na versão atual, o [dashboard de aplicação](../grafana/dashboards/aplicacao.json) mostra a taxa de respostas 5xx coletada pelo Prometheus. A execução e as capturas estão no [relatório de observabilidade](../docs/observabilidade/relatorio.pdf).

* **Cenário Positivo:** Erros de cliente (4xx) e de servidor (5xx) são contabilizados separadamente em logs de auditoria.
* **Cenário Negativo:** Taxa de erro 503 superior a 5% em 1 minuto dispara alerta crítico no painel de operações.

```mermaid
stateDiagram-v2
    [*] --> InterceptarChamadasGateway

    state "Classificação de Respostas HTTP" as InterceptarChamadasGateway {
        [*] --> CategorizarCodigos
        state "Separar Respostas de Sucesso (2xx),<br/>Erros de Cliente (4xx) e de Servidor (5xx)" as CategorizarCodigos
    }

    InterceptarChamadasGateway --> AlertaCritico5xx : Erros HTTP 503 > 5% em 1 min<br/>(Pico Consecutivo)
    InterceptarChamadasGateway --> ContabilizacaoNormal : Tráfego Operacional com Taxas Normais

    state "Alerta de Indisponibilidade" as AlertaCritico5xx {
        [*] --> DispararAlertaPainelRede
        state "Sinalizar Estado Crítico no Painel<br/>e Notificar Equipe de Suporte de Rede" as DispararAlertaPainelRede
    }

    state "Registro e Auditoria" as ContabilizacaoNormal {
        [*] --> ConsolidarLogsTrafego
        state "Contabilizar e Categorizar Taxas 4xx e 5xx<br/>para Relatórios de Auditoria" as ConsolidarLogsTrafego
    }

    AlertaCritico5xx --> [*]
    ContabilizacaoNormal --> [*]
```

---

<a id="rsdus06"></a>
### RSDUS06 — Painel de Monitoramento da Qualidade de Rede e Telemetria
* **Cenário Positivo:** Painel gráfico renderiza vazão, latência e status `ONLINE` dos nós em tempo real.
* **Cenário Negativo:** Perda de sinal de veículo por tempo superior ao timeout altera status para `OFFLINE` com alerta visual.

```mermaid
stateDiagram-v2
    [*] --> MonitorarConexoesAtivas

    state "Processamento de Sinais de Rede" as MonitorarConexoesAtivas {
        [*] --> ChecarHeartbeatVeiculos
        state "Processar Heartbeats e Pacotes<br/>de Telemetria em Tempo Real" as ChecarHeartbeatVeiculos
    }

    MonitorarConexoesAtivas --> TimeoutConexaoVeiculo : Ausência de Sinal > Tempo Limite<br/>(Veículo em Transporte)
    MonitorarConexoesAtivas --> NósOnlineAtivos : Transmissão Contínua sem Quedas

    state "Alerta Visual de Desconexão" as TimeoutConexaoVeiculo {
        [*] --> SetStatusOffline
        state "Transicionar Nó para OFFLINE / TIMEOUT<br/>e Emitir Alerta Visual no Painel" as SetStatusOffline
    }

    state "Renderização em Tempo Real" as NósOnlineAtivos {
        [*] --> ExibirGraficosVazao
        state "Renderizar Gráficos Dinâmicos de Vazão,<br/>Latência e Nós com Status ONLINE" as ExibirGraficosVazao
    }

    TimeoutConexaoVeiculo --> [*]
    NósOnlineAtivos --> [*]
```

---

<a id="rsdus07"></a>
### RSDUS07 — Plano de Migração e Implantação do Ambiente de Rede
* **Cenário Positivo:** Checklist de migração detalha firewall, DNS, certificados SSL/TLS e contingência, sendo aprovado.
* **Cenário Negativo:** Proposta com tráfego HTTP puro sem criptografia em portas abertas é bloqueada pela equipe de segurança.

```mermaid
stateDiagram-v2
    [*] --> SubmeterPlanoMigracao

    state "Revisão de Segurança e Checklist" as SubmeterPlanoMigracao {
        [*] --> ValidarTopicosPlano
        state "Verificar Portas de Firewall, DNS, Rotas,<br/>Certificados SSL/TLS e Roteiro de Rollback" as ValidarTopicosPlano
    }

    SubmeterPlanoMigracao --> RejeitarPlanoSemCriptografia : Telemetria via HTTP Puro / Porta Aberta<br/>(Sem Certificado SSL/TLS)
    SubmeterPlanoMigracao --> AprovarChecklistMigracao : Regras de Segurança e TLS Validadas

    state "Bloqueio por Insegurança" as RejeitarPlanoSemCriptografia {
        [*] --> ExigirAdequacaoHTTPS
        state "Rejeitar Plano e Exigir HTTPS/TLS<br/>Obrigatório antes da Implantação" as ExigirAdequacaoHTTPS
    }

    state "Plano Homologado" as AprovarChecklistMigracao {
        [*] --> HomologarRoteiro
        state "Aprovar Checklist Cobrindo Setup Inicial<br/>e Procedimentos de Contingência" as HomologarRoteiro
    }

    RejeitarPlanoSemCriptografia --> [*]
    AprovarChecklistMigracao --> [*]
```

---

<a id="rsdus08"></a>
### RSDUS08 — Implantação do Ambiente de Comunicação em Produção

**Cenário proposto para produção.** A [publicação atual da demonstração](../docs/arquitetura/diagramas/deploy-atual.md) usa HTTPS no IP público com Caddy.

* **Cenário Positivo:** Portas de firewall ativas, DNS resolvido, certificado TLS instalado e telemetria recebida em produção com sucesso.
* **Cenário Negativo:** Certificado SSL/TLS inválido impede a abertura do tráfego público e notifica incidente de segurança.

```mermaid
stateDiagram-v2
    [*] --> ExecutarSetupProducao

    state "Execução das Etapas de Implantação" as ExecutarSetupProducao {
        [*] --> ConfigurarInfraRede
        state "Configurar Regras de Firewall,<br/>Apontar DNS e Instalar Certificados SSL/TLS" as ConfigurarInfraRede
        state "Testar Conectividade do Canal<br/>de Telemetria em Produção" as TestarConectividade
        ConfigurarInfraRede --> TestarConectividade
    }

    ExecutarSetupProducao --> FalhaCertificadoSSL : Certificado SSL/TLS Inválido / Ausente
    ExecutarSetupProducao --> RedeProducaoOperacional : Todas as Conexões Estabelecidas

    state "Bloquear Entrada em Produção" as FalhaCertificadoSSL {
        [*] --> BloquearEntradaProducao
        state "Bloquear Operação em Produção e Notificar<br/>Equipe sobre Erro de Certificado" as BloquearEntradaProducao
    }

    state "Rede 100% Operacional" as RedeProducaoOperacional {
        [*] --> ValidarTransmissaoReal
        state "Ativar HTTPS/TLS, Resolver DNS e Validar<br/>Recepção de Dados dos Veículos em Produção" as ValidarTransmissaoReal
    }

    FalhaCertificadoSSL --> [*]
    RedeProducaoOperacional --> [*]
```

---

## 👥 Equipe do Projeto

Projeto Integrador desenvolvido para o curso de Análise e Desenvolvimento de Sistemas — **CESAR School (2026.2 — 3º Semestre)**.

---

## 📄 Licença

Este projeto está sob a licença [MIT](https://opensource.org/licenses/MIT).
