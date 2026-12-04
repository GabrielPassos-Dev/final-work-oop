# Autoria do grupo 202535012-202535003-202535024

## Lucas Nascimento (202535012)

- **Classes e pacotes:**
  - `almoxarifado.Almoxarifado` e `almoxarifado.Insumo`: Implementação completa do estoque, construtor, métodos
    estáticos e enum de insumos.
  - `androide.Androide`: Base da classe abstrata, métodos de estado e progressão (`integridade`,
    `recalcularAtividade`, `modificador`, `informacoes`, `estadoAtual`), validações (`validarCondicoes`, métodos de
    aptidão), ações (`lubrificar`, `recarregar`), `equals` e `hashCode`.
  - `androide.Holo`, `Nautilus`, `Sentinela` e `Tita`: Construtores e implementação dos métodos de atividades.
  - `exceptions.BateriaBaixaException`, `IntegridadeBaixaException` e `LubrificacaoBaixaException`: Criação das
    exceções customizadas para atributos abaixo do esperado.
  - `arquivo.LeitorCsv`, `arquivo.EscritorCsv`, `arquivo.AndroideCsv`, `arquivo.EstoqueCsv` e
    `arquivo.EstatisticasCsv`: Leitura e escrita de arquivos CSV sem bibliotecas externas, importação e exportação
    de androides, carregamento do estoque inicial e exportação das estatísticas.
  - Revisão geral de código e refatorações pontuais.

- **Diagrama UML:**
  - Representação dos modelos `Holo`, `Nautilus`, `Sentinela`, `Tita` e suas ligações.
  - Criação da legenda e padronização de cores.
  - Representação das classes do pacote de arquivo: `AndroideCsv`, `EscritorCsv`, `EstatisticasCsv`, `EstoqueCsv`, `LeitorCsv`.

- **ADRs:** autor dos ADRs `----` e `----`; revisor do ADR `----`.

- **Funcionalidades:**
  - **Gestão e progressão:** Criação de androides, cálculo de integridade, verificação de atividade, modificador por
    nível, progressão de XP e exibição de status.
  - **Atividades e validações:** Validação centralizada de requisitos, aptidão para treinar, mapear, diagnosticar e
    competir, controles de recarga e implementação das atividades nos modelos `Holo`, `Nautilus`, `Sentinela` e
    `Tita`.
  - **Almoxarifado e lubrificação:** Controle de estoque de insumos, cálculo de ganho de lubrificação, validação de
    compatibilidade insumo–modelo e fluxo de lubrificação (`lubrificar` e `podeSerLubrificado`).
  - **Identificação:** Comparação personalizada via `equals` e `hashCode` em `Androide`.
  - **Arquivos CSV:** Importação e exportação de androides, carregamento do estoque inicial, exportação de
    estatísticas com nomes de arquivo com data e hora e tratamento de linhas inválidas sem encerrar o programa.

## Daniel Behrensdorf (202535003)

- **Classes e pacotes:** ...

- **Diagrama UML:** ...

- **ADRs:** ...

- **Funcionalidades:** ...

## Gabriel Passos (202535024)

- **Classes e pacotes:**
  - `almoxarifado.Insumo`: Refatoração e segregação de responsabilidade, uso de ENUM com construtor, atributos e
    metodos
  - `androide.Androide`: Refatoração com abstração de metodos (`criar`, `efeitoTreino`, `efeitoDiagnostico`,
    `efeitoMapeamento`, `efeitoCompeticao`, `desgastePorTurno`, `beneficioFirmware`, `valorRecarga`), regras internas
    refatoradas (exigencia de projeto, ex: `exigirAtivo`, validação de projeto, ex: `validarNome`, aplicação de
    projeto, ex: `aplicarAtividade`).
  - `androide.Falcao`, `androide.FalcaoOrbital`: Construtores e implementação dos métodos de aplicação dos efeitos da atividade.
  - `oficina.Frota` : Implementação completa de metodos, atributos e para controle de frota de androide.
  - `oficina.Oficina` : Implementação completa de metodos, atributos, dependencias para controle de fluxo da oficina e passagem de tempo.
  - `docs.REQUISITOS-Oficina-de-Androides` : Definição de documentação sobre requisitos de projeto.
  - Definição de estrutura de projeto e documentação.
  - Revisão geral de código, refatoração e correções no projeto.

- **Diagrama UML:**
  - Representação dos modelos `Falcao`, `FalcaoOrbital` e suas ligações.

- **ADRs:** ...

- **Funcionalidades:** ...
