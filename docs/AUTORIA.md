# Autoria do grupo 202535012-202535003-202535024

## Lucas Nascimento (202535012)

- **Classes e pacotes:**
  - `Main`: Ponto de entrada da aplicação e inicialização da `Oficina` com a interface de console.
  - `ui.InterfaceOficina` e `ui.LeitorTerminal`: Interface interativa de terminal cobrindo as 18 ações obrigatórias, leitura segura de entradas e exibição de estatísticas e mensagens.
  - `oficina.Almoxarifado` e `oficina.Insumo`: Implementação base do estoque, construtor, regras de reposição e enum de insumos.
  - `androide.Androide`, `androide.Modelo` e `estado.Estado`: Base da classe abstrata, cálculo de integridade, modificador por nível, progressão, exibição (`informacoes`, `estadoAtual`), enum de modelos/estados, `equals` e `hashCode`.
  - `androide.Holo`, `Nautilus`, `Sentinela` e `Tita`: Estrutura inicial dos modelos concretos e implementação das atividades.
  - `exceptions.*` (`AndroideInativoException`, `ArquivoInvalidoException`, `BateriaBaixaException`, `EstadoAtualInvalidoException`, `HabilidadeIndisponivelException`, `IntegridadeBaixaException`, `LubrificacaoBaixaException`, `NaoPodeSerLubrificadoException`, `NivelNaoMultiploDeQuinzeException`, `UltimaRecargaException`): Exceções de domínio para validações e leitura de arquivos.
  - `arquivo.LeitorCsv`, `arquivo.EscritorCsv`, `arquivo.AndroideCsv`, `arquivo.EstoqueCsv` e `arquivo.EstatisticasCsv`: Leitura e escrita de arquivos CSV sem bibliotecas externas, importação e exportação de androides, carregamento do estoque inicial e exportação das estatísticas.
  - Revisão geral, simplificação e correções de bugs no projeto.

- **Diagrama UML:**
  - Representação dos modelos `Holo`, `Nautilus`, `Sentinela`, `Tita` e suas ligações.
  - Criação da legenda e padronização de cores.
  - Representação das classes do pacote de arquivo: `AndroideCsv`, `EscritorCsv`, `EstatisticasCsv`, `EstoqueCsv`, `LeitorCsv`.

- **ADRs:** autor dos ADRs `0004` e `0005`; revisor do ADR `0001`.

- **Funcionalidades:**
  - **Interface de console e usabilidade:** Menu completo das 18 ações, seleção por índice, leitura tolerante a falhas de entrada e feedback de evolução/turnos/erros.
  - **Gestão e progressão:** Criação de androides, cálculo de integridade, verificação de atividade, modificador por nível, progressão de XP e exibição de status.
  - **Atividades e validações:** Validação centralizada de requisitos, aptidão para treinar, mapear, diagnosticar e competir, controles de recarga e tratamento por exceções.
  - **Almoxarifado e lubrificação:** Controle de estoque de insumos, cálculo de ganho de lubrificação e fluxo de lubrificação.
  - **Identificação:** Comparação personalizada via `equals` e `hashCode` considerando todos os 8 atributos em `Androide`.
  - **Arquivos CSV:** Importação e exportação de androides, carregamento do estoque inicial, exportação de estatísticas com nomes únicos por data/hora e tratamento de linhas inválidas sem encerrar o programa.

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
