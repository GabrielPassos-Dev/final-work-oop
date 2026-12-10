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
  - Representação de `Main`, `InterfaceOficina` e `LeitorTerminal`.

- **ADRs:** autor dos ADRs `0004` e `0005`; revisor dos ADRs `0001` e `0007`.

- **Funcionalidades:**
  - **Interface de console e usabilidade:** Menu completo das 18 ações, seleção por índice, leitura tolerante a falhas de entrada e feedback de evolução/turnos/erros.
  - **Gestão e progressão:** Criação de androides, cálculo de integridade, verificação de atividade, modificador por nível, progressão de XP e exibição de status.
  - **Atividades e validações:** Validação centralizada de requisitos, aptidão para treinar, mapear, diagnosticar e competir, controles de recarga e tratamento por exceções.
  - **Almoxarifado e lubrificação:** Controle de estoque de insumos, cálculo de ganho de lubrificação e fluxo de lubrificação.
  - **Identificação:** Comparação personalizada via `equals` e `hashCode` considerando todos os 8 atributos em `Androide`.
  - **Arquivos CSV:** Importação e exportação de androides, carregamento do estoque inicial, exportação de estatísticas com nomes únicos por data/hora e tratamento de linhas inválidas sem encerrar o programa.

## Daniel Behrensdorf (202535003)

- **Classes e pacotes:**
  - `habilidade.AutoReparavel`, `habilidade.Autodidata`, `habilidade.Holografico`, `habilidade.Submersivel` e `habilidade.Voador`: Criação das interfaces de habilidades especiais dos androides e implementação de todas as habilidades especiais nos modelos concretos (`Falcao`, `FalcaoOrbital`, `Holo`, `Nautilus` e `Tita`).
  - `oficina.Frota`: Criação dos métodos de estatísticas da frota, todos os definidos após o método `listar` (`estaVazia`, `getTamanho`, `contarPorModelo`, `contarAtivos`, `contarDesativados`, `getTotalCriados`, `maiorNivel` e `menorNivel`).
  - `oficina.Frota` (importação): Implementação da importação de androides (`List`) para a frota (`adicionarTodos`).
  - `oficina.Almoxarifado` (importação): Implementação da importação do estoque para o almoxarifado utilizando `EnumMap`.
  - `arquivo.LeitorCsv`: Adição de `validarArquivo` após revisão dos arquivos.

- **Diagrama UML:**
  - Representação das classes `Androide` e do record `Efeito`.
  - Representação de `Oficina` e `Frota`.
  - Representação dos enums `Modelo` e `Estado`.

- **ADRs:** autor dos ADRs `0002` e `0006`; revisor dos ADRs `0003` e `0005`.

- **Funcionalidades:**
  - **Habilidades especiais:** Implementação das habilidades especiais dos androides (auto-reparo, autodidatismo, holografia, submersão e voo) por meio de interfaces dedicadas.
  - **Estatísticas da frota:** Contagem total, por modelo, de androides ativos e desativados, total de androides criados e identificação dos androides de maior e menor nível.
  - **Importação para a frota:** Inclusão em lote de androides importados na `Frota`.
  - **Importação de estoque:** Carregamento do estoque inicial no `Almoxarifado` via `EnumMap`.
  - **Validação de arquivos:** Validação dos arquivos CSV lidos por `LeitorCsv` (`ValidarArquivo`), evitando o processamento de arquivos inválidos.

## Gabriel Passos (202535024)

- **Classes e pacotes:**
  - `oficina.Insumo`: Refatoração e segregação de responsabilidade, uso de enum com construtor, atributos e
    métodos (`getGanhoLubrificacao`, `compativelCom`).
  - `oficina.Almoxarifado`: Conversão de classe estática para instância, com controle de estoque (`getQuantidade`,
    `temEstoque`, `retirar`) e regra de reposição (`repor`).
  - `androide.Androide`: Refatoração para classe abstrata com fábrica estática (`criar`) e abstração de métodos
    (`efeitoTreino`, `efeitoDiagnostico`, `efeitoMapeamento`, `efeitoCompeticao`, `desgastePorTurno`,
    `beneficioFirmware`, `valorRecarga`), regras internas refatoradas (exigência de projeto, ex.: `exigirAtivo`;
    validação de projeto, ex.: `validarNome`; aplicação de projeto, ex.: `aplicarAtividade`) e aplicação do
    modificador de nível nas habilidades especiais (`aplicarHabilidade`).
  - `androide.Falcao`, `androide.FalcaoOrbital`: Construtores e implementação dos métodos de aplicação dos efeitos da
    atividade e das habilidades especiais (`voar` e `aprenderPorReforco`).
  - `habilidade.Voador` e `habilidade.Autodidata`: Definição dos métodos das interfaces.
  - `oficina.Frota`: Implementação completa de métodos e atributos para controle da frota de androides.
  - `oficina.Oficina`: Implementação completa de métodos, atributos e dependências para controle de fluxo da oficina e passagem de tempo.
  - `docs/REQUISITOS-Oficina-de-Androides.md`: Definição da documentação sobre os requisitos do projeto.
  - Definição de estrutura de projeto e documentação.
  - Revisão geral de código, refatoração e correções no projeto.

- **Diagrama UML:**
  - Representação dos modelos `Falcao`, `FalcaoOrbital` e suas ligações.
  - Representação de todas as interfaces de habilidades especiais (`AutoReparavel`, `Autodidata`, `Holografico`, `Submersivel`, `Voador`).
  - Representação de `Almoxarifado` e do enum `Insumo`.

- **ADRs:** autor dos ADRs `0001`, `0003` e `0007`; revisor dos ADRs `0002`, `0004` e `0006`.

- **Funcionalidades:**
  - **Hierarquia de modelos:** Criação de androides por fábrica estática (`Androide.criar`), atividades padronizadas na classe base (métodos `final`) com efeitos específicos de cada modelo, sem permitir androide genérico (classe base abstrata).
  - **Passagem do tempo:** Cada atividade ou habilidade executada com sucesso consome 1 unidade de tempo; a cada 5 unidades fecha-se um turno e todos os androides da frota sofrem desgaste automaticamente. Ações recusadas não consomem tempo.
  - **Coordenação da oficina:** `Oficina` como ponto central que delega as atividades aos androides e integra frota, almoxarifado e passagem do tempo.
  - **Compatibilidade de insumos:** Cada insumo conhece os modelos compatíveis, e a lubrificação só baixa o estoque quando realmente acontece.
  - **Remoção de androides:** Remoção de um androide da frota com retorno indicando se a operação ocorreu.
  - **Competição uma vez por nível:** Controle dos níveis já disputados, impedindo que o androide dispute a competição do mesmo nível mais de uma vez.
  - **Validação dos dados do androide:** Nome não vazio, idade não negativa e atributos dentro da faixa 0–99 na criação, tanto pelo cadastro quanto pela importação.
  - **Limite no nível máximo:** Ao atingir o nível 99, a experiência fica limitada a 99.
