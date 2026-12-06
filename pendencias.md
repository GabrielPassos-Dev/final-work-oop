# Pendências e Revisão do Projeto — Oficina de Androides (DCC025)

Este documento consolida os **bugs encontrados**, **pendências técnicas de código** e **pendências de documentação/entrega**, comparando o código atual com a especificação do PDF do trabalho.

---

## Status Geral do Projeto (excluindo documentação e UML)

**O código está quase completo, mas ainda precisa de 1 correção crítica e poucos ajustes pontuais antes da entrega final.**

- **O que já está completo e funcionando:**
  - Hierarquia de modelos (`Androide` abstrata + 6 modelos concretos + `FalcaoOrbital` herdando de `Falcao`).
  - Todas as 5 interfaces de habilidades especiais (`Voador`, `Holografico`, `Submersivel`, `AutoReparavel`, `Autodidata`).
  - Todas as atividades, requisitos, modificador de nível, atualização automática e encapsulada de firmware (`private`), desgaste por turno e passagem do tempo (`Oficina`).
  - Controle de estoque (`Almoxarifado` + `Insumo` sem herança de compatibilidade) e reposição.
  - Leitura e escrita CSV sem bibliotecas externas (`LeitorCsv`, `EscritorCsv`, `AndroideCsv`, `EstatisticasCsv`).
  - Interface interativa de terminal (`Main` + pacote `br.ufjf.dcc.ui`) cobrindo todas as **18 ações obrigatórias** do menu, estatísticas e tratamento de entradas inválidas.

- **O que impede de considerar 100% pronto no código:**
  - **1 bug crítico** na leitura de `dados/estoque.csv` (`EstoqueCsv` x `Insumo`).
  - **1 bug de validação** de nome em `Androide.validarNome` (`"."` no lugar de `";"`).
  - **Pequenos ajustes** de mensagens, newline e organização sugerida na revisão.

---

## 1. Erros e Bugs no Código (com solução)

### [CRÍTICO] 1.1 `OLEO_SINTETICO` ignorado ao carregar `dados/estoque.csv`
- **Onde está:** `src/main/java/br/ufjf/dcc/arquivo/EstoqueCsv.java` (linha 41) em conflito com `src/main/java/br/ufjf/dcc/almoxarifado/Insumo.java` (linha 8).
- **O que acontece:** `Insumo` define a constante como `OLEO_SINTETICO`, mas `EstoqueCsv.lerInsumo` faz:
  ```java
  String nomeNoEnum = texto.equals("OLEO_SINTETICO") ? "OLEO_SINTETICO_LEVE" : texto;
  return Insumo.valueOf(nomeNoEnum);
  ```
  Ao iniciar o sistema, a linha `OLEO_SINTETICO;2` de `dados/estoque.csv` falha com `IllegalArgumentException` e é ignorada (`Linha ignorada (OLEO_SINTETICO;2): insumo desconhecido 'OLEO_SINTETICO'`), deixando `OLEO_SINTETICO` com quantidade `0` em vez de `2`.
- **Como resolver:** Remover o ternário em `EstoqueCsv.lerInsumo` e usar diretamente `Insumo.valueOf(texto)`:
  ```java
  private static Insumo lerInsumo(String texto) {
      try {
          return Insumo.valueOf(texto);
      } catch (IllegalArgumentException e) {
          throw new IllegalArgumentException("insumo desconhecido '" + texto + "'");
      }
  }
  ```

---

### [MÉDIO] 1.2 `Androide.validarNome` bloqueia `"."` em vez de `";"`
- **Onde está:** `src/main/java/br/ufjf/dcc/androide/Androide.java` (linhas 271–273).
- **O que acontece:**
  ```java
  if (nome.contains(".")) {
      throw new IllegalArgumentException("nome não pode conter '.'");
  }
  ```
  Provavelmente a intenção era bloquear o separador do CSV (`";"`). Do jeito atual, o domínio rejeita nomes legítimos com ponto (ex.: `R2.D2`) e não protege o modelo caso algum código chame `Androide.criar` com `";"` no nome (o que quebraria a contagem de colunas ao exportar/reimportar CSV). *(Obs.: `InterfaceOficina` já bloqueia `";"` na camada de menu, mas o domínio ainda permite).*
- **Como resolver:** Trocar a validação em `Androide.validarNome` para bloquear `";"`:
  ```java
  if (nome.contains(";")) {
      throw new IllegalArgumentException("nome não pode conter ';'");
  }
  ```
  E ajustar a validação correspondente em `InterfaceOficina.cadastrarAndroide()` para permitir `"."` caso desejado, mantendo o bloqueio de `";"`.

---

### [DECISÃO / ATENÇÃO] 1.3 Modificador de nível aplicado em `FalcaoOrbital.aprenderPorReforco()`
- **Onde está:** `src/main/java/br/ufjf/dcc/androide/FalcaoOrbital.java` (linhas 29–32) e `src/main/java/br/ufjf/dcc/androide/Androide.java` (linhas 177–180).
- **O que acontece:** `aprenderPorReforco()` chama `aplicarHabilidade(...)`, que delega a `aplicarAtividade(...)`. Com isso, o ganho de `+40` XP sofre subtração do modificador de nível (`40 - nivel / 10`).
- **Avaliação:** O PDF (p. 9) diz *"imediatamente soma 40 à sua Experiência"* sem deixar explícito se o modificador de nível incide sobre habilidades especiais. A abordagem atual funciona e já foi justificada no **ADR 0002**.
- **Como resolver (se o grupo preferir +40 fixos):** Trocar a chamada dentro de `Androide.aplicarHabilidade` de `aplicarAtividade(efeito)` para `aplicarSemModificador(efeito)` (lembrando de também atualizar `ultimaAcaoFoiRecarga = false;`), e atualizar o ADR 0002 caso mudem. Se mantiverem como está, apenas garantam que o grupo sabe explicar essa escolha na apresentação.

---

### [BAIXO] 1.4 Erros de digitação em mensagens de exceção e falta de quebra de linha em `informacoes()`
- **Onde está:** `src/main/java/br/ufjf/dcc/androide/Androide.java` (linhas 151, 186, 202, 208 e 343–350).
- **O que acontece:**
  - Linha 151: `"isumo nao pode ser nulo"` → falta o `n` em `insumo` e acento em `não`.
  - Linha 186: `"está desativada"` → discorda do substantivo masculino `"androide"`.
  - Linhas 202 e 208: `"pelo menso %d"` (sem `)` final) → erro de digitação (`"pelo menos %d)"`).
  - Linha 344–349 (`informacoes()`): `System.out.printf(...)` não termina com `%n` / `\n`.
- **Como resolver:** Corrigir as strings nas mensagens de exceção e adicionar `%n` ao final do `printf` em `Androide.informacoes()`.

---

## 2. Melhorias e Itens Faltantes de Código (para a revisão)

### 2.1 Mover métricas da frota para `Frota.java` (coesão / SRP)
- **Onde está:** `src/main/java/br/ufjf/dcc/oficina/Frota.java` (comentário na linha 53) e `src/main/java/br/ufjf/dcc/ui/EstatisticasOficina.java`.
- **O que falta:** `Frota.java` já deixa um `// contarDesativados(), maiorNivel(), menorNivel(), buscarPorNome(String)` planejado. Hoje esses cálculos estão funcionando normalmente dentro de `EstatisticasOficina` (pacote `ui`), porque a interface foi feita sem mexer nas demais classes.
- **Como implementar na revisão:**
  1. Adicionar em `Frota`:
     - `public long contarDesativados()` (`return tamanho() - contarAtivos();`)
     - `public List<Androide> comMaiorNivel()` / `Optional<Androide> maiorNivel()`
     - `public List<Androide> comMenorNivel()` / `Optional<Androide> menorNivel()`
  2. Atualizar `EstatisticasOficina` para consumir esses métodos de `Frota`.

### 2.2 Robustez extra na leitura de CSV vazio / cabeçalho inválido
- **Onde está:** `src/main/java/br/ufjf/dcc/arquivo/LeitorCsv.java` (linhas 25–46).
- **O que acontece:** Se um CSV importado pelo usuário estiver completamente vazio (`0` linhas) ou não tiver o cabeçalho esperado, `LeitorCsv` começa o loop em `i = 1` e apenas retorna lista vazia sem avisar que o arquivo estava vazio.
- **Como resolver:** Verificar `if (todasAsLinhas.isEmpty())` em `LeitorCsv.ler`, imprimindo `"Arquivo vazio: " + caminho`. Opcionalmente, comparar `todasAsLinhas.get(0)` com o cabeçalho esperado em `AndroideCsv`/`EstoqueCsv` (ou aceitar qualquer primeira linha como cabeçalho, avisando apenas se vazio).

### 2.3 Acentuação UTF-8 no terminal do Windows
- **Onde está:** `Main.java` / `LeitorTerminal.java` / execução no PowerShell/CMD do Windows.
- **O que acontece:** No console padrão do Windows (quando não configurado para UTF-8), caracteres acentuados como `ã`, `ç`, `í` podem aparecer como `` ao rodar pelo terminal fora do IntelliJ.
- **Como resolver:**
  - Garantir que o IntelliJ esteja com codificação UTF-8 (já configurado em `.idea/encodings.xml` / `pom.xml`), **ou** rodar `chcp 65001` no terminal Windows antes de executar `java`, **ou** na revisão avaliar o uso explícito de `StandardCharsets.UTF_8` em `System.out` (`PrintStream`) e `Scanner` se o ambiente de apresentação usar console UTF-8. *(Testar na máquina onde será feita a apresentação ao professor).*

### 2.4 Limpeza de arquivos de build/Maven antes de gerar o `.zip`
- **Onde está:** raiz do projeto (`pom.xml`, `target/`).
- **O que observar:** O PDF proíbe dependências Maven/Gradle. O `pom.xml` atual não declara dependências externas (só configura Java 21), e o código compila diretamente com `javac` puro. Ainda assim, na montagem do `.zip` de entrega, incluir apenas o exigido pelo edital (código-fonte em `src/`, UML em PDF/PNG, `dados/` originais e `docs/`), sem `target/` nem arquivos temporários de IDE.

---

## 3. Pendências de Documentação, Autoria e Entrega (etapa final)

1. **Tags `@author` no Javadoc de TODAS as classes (obrigatório):**
   - Atualmente nenhuma classe dos pacotes pré-existentes (`almoxarifado`, `androide`, `arquivo`, `estado`, `exceptions`, `habilidade`, `oficina`) nem as classes de `ui`/`Main` têm `@author`.
   - **Ação:** Adicionar `/** ... @author Nome (matrícula) */` acima de toda classe/interface/enum/exception, em total coerência com `docs/AUTORIA.md`.

2. **Completar os 3 ADRs livres (`0005`, `0006`, `0007`) — 1 por integrante:**
   - Sugestões de temas reais já presentes no código:
     - `0005-representacao-almoxarifado-e-compatibilidade.md` (`Almoxarifado` + `EnumMap` + `Insumo` com `Set<Modelo>` evitando herança de insumos).
     - `0006-estrategia-de-excecoes-e-validacao.md` (uso de `RuntimeException` customizadas no pacote `exceptions` para não encerrar o programa e centralização em `exigirCondicoes`).
     - `0007-interface-console-e-estatisticas.md` (separação da camada `ui` — `InterfaceOficina`, `EstatisticasOficina`, `LeitorTerminal` — e seleção por índice para evitar colisão de nomes iguais com atributos distintos).
   - **Regra obrigatória:** cada integrante deve ser **autor principal de pelo menos 2 ADRs** e **revisor de pelo menos 1 ADR** (sempre pessoas diferentes entre autor e revisor).

3. **Atualizar `docs/AUTORIA.md`:**
   - Preencher a seção de **Daniel Behrensdorf**, atualizar as listas de ADRs dos 3 integrantes, incluir a autoria da interface (`Main` e `br.ufjf.dcc.ui`) e conferir se tudo bate com os `@author` do código.

4. **Atualizar e exportar o Diagrama UML:**
   - Atualizar `Diagrama-UML.xml` removendo métodos/atributos antigos (`ativo`, `ultimaRecarga`, `integridade()`, `verificaQuantidade()`, `OLEO_SINTETICO_LEVE`, etc.) e adicionando `Oficina`, `Frota`, pacote `ui` (`InterfaceOficina`, `EstatisticasOficina`, `LeitorTerminal`) e `Main`.
   - Exportar o diagrama final em **PDF ou PNG** para incluir no `.zip`.

5. **Atualizar `README.md`:**
   - Substituir o placeholder `*[description project]*` e corrigir o comando de execução (`br.ufjf.dcc.Main` em vez de `com.seu.pacote.Main`).

6. **Conferência final do `.zip`:**
   - Nome: `202535012-202535003-202535024.zip` (conferir a ordem/matrículas).
   - Conferir que `dados/androides.csv` e `dados/estoque.csv` estão **intactos** (`git diff dados/` vazio).
   - Conferir que **todos os 3 integrantes** dominam o projeto inteiro para a apresentação ao vivo.
