# Oficina de Androides: checklist de requisitos

**DCC025 (Orientação a Objetos), Trabalho 3, 2026.3**
**Prazo:** 13/12/2026 às 23:59, pelo Google Classroom (−5 pontos por dia de atraso)
**Linguagem:** Java, aplicação de console. Só pode usar a JDK, **sem nenhuma biblioteca externa**.

> Como usar: marque `[x]` em cada item concluído. Os IDs (ex.: `AND-03`) servem para referenciar itens nos commits, nos ADRs ou nas conversas do grupo.
> A seção **⚠️ Ambiguidades** no final lista pontos que o PDF não deixa claros. Vale a gente decidir, registrar em ADR ou perguntar ao professor.

---

## 0. Entrega e regras gerais

- [ ] `ENT-01` Grupo de **exatamente 3** integrantes
- [ ] `ENT-02` **Todos** programam **e** participam do diagrama UML. Ninguém pode ficar só com diagrama ou só com documentação
- [ ] `ENT-03` Entrega em **um único `.zip`**. Qualquer outro formato é descartado
- [ ] `ENT-04` Nome do arquivo: `MatriculaAluno1-MatriculaAluno2-MatriculaAluno3.zip` (ex.: `202365001AC-202465002-202465003.zip`)
- [ ] `ENT-05` O `.zip` contém:
  - [ ] Código-fonte
  - [ ] Diagrama de classes UML (**PDF ou PNG**)
  - [ ] Pasta `dados/` com os arquivos de entrada **originais, sem modificação**
  - [ ] Pasta `docs/` com os ADRs e o `AUTORIA.md`
- [ ] `ENT-06` Nenhuma biblioteca externa (sem `.jar` de terceiros, sem dependências Maven/Gradle)
- [ ] `ENT-07` Depois da entrega, **agendar a apresentação** com o professor
- [ ] `ENT-08` Trabalhos que não seguem as especificações são desconsiderados

---

## 1. Androides: atributos e regras base

### 1.1 Carga e unicidade
- [ ] `AND-01` Na inicialização, carregar os androides de `dados/androides.csv`
- [ ] `AND-02` Androides com **todos os atributos iguais** são o **mesmo androide** (mesmo objeto). Isso exige `equals`/`hashCode`
- [ ] `AND-03` **Sem duplicados** na carga inicial, na importação e no cadastro

### 1.2 Atributos (todos os modelos)
| Atributo | Faixa | Observação |
|---|---|---|
| Nome | texto | identificação |
| Idade | inteiro | anos desde a montagem |
| Nível | 0–99 | capacidade da IA |
| Experiência | 0–99 | ao chegar a 100: **sobe de nível** e mantém só o excedente. No nível 99, a experiência trava em 99 |
| Bateria | 0–99 | 99 = carga cheia |
| Lubrificação | 0–99 | 99 = perfeita |
| Estabilidade | 0–99 | 99 = totalmente estável |
| Integridade | calculada | `(bateria + lubrificação + estabilidade) / 3`, divisão inteira |

- [ ] `AND-04` Todos os atributos acima foram implementados
- [ ] `AND-05` Integridade calculada com média inteira (parte decimal descartada)
- [ ] `AND-06` Se Bateria, Lubrificação **ou** Estabilidade chegar a **0**, a Integridade vira **0**
- [ ] `AND-07` Integridade = 0 → **pane geral, androide desativado**
- [ ] `AND-08` Androide desativado só pode **Exibir Informações** e **Exibir Estado Atual**
- [ ] `AND-09` Bateria, Lubrificação e Estabilidade ficam **sempre entre 0 e 99** (*clamp*: ganho acima de 99 fica 99, consumo abaixo de 0 fica 0)
- [ ] `AND-10` Experiência ≥ 100 → sobe de nível **automaticamente**, mantém o excedente e dispara **Atualizar Firmware**
- [ ] `AND-11` No nível 99, a experiência fica limitada a 99
- [ ] `AND-12` Androide cadastrado pelo menu começa com: nível 0, experiência 0, Bateria = Lubrificação = Estabilidade = **80**

---

## 2. Modelos

| Enum CSV | Modelo | Descrição |
|---|---|---|
| `FALCAO` | Falcão | Resgate, voa com propulsores, sistemas robustos, **IA aprende mais rápido** |
| `HOLO` | Holo | Recepção com projetor holográfico. Recupera estabilidade rápido, mas **descarrega a bateria fácil** |
| `SENTINELA` | Sentinela | Vigilância noturna. **Consome pouquíssima** bateria e lubrificação, mas a IA evolui devagar |
| `NAUTILUS` | Nautilus | Pesquisa submarina. Sistemas redundantes, recupera rápido depois de recarregar |
| `TITA` | Titã | Industrial de carga pesada. Muito resistente, mas **exige lubrificação frequente** |
| `FALCAO_ORBITAL` | Falcão Orbital | Versão rara do Falcão para missões espaciais. **Herda tudo do Falcão** (inclusive os valores das tabelas) e tem habilidades extras |

- [ ] `MOD-01` Os 6 modelos foram implementados
- [ ] `MOD-02` **Nenhum androide pode ser só "Androide" genérico**. A classe base deve ser **abstrata**
- [ ] `MOD-03` O Falcão Orbital reaproveita o Falcão (herança) e usa os **mesmos valores de tabela**, inclusive desgaste e firmware
- [ ] `MOD-04` ⚠️ A **compatibilidade de insumos NÃO é herdada** (ver Lubrificar)

---

## 3. Exibição e estados (Enum obrigatório)

- [ ] `EXI-01` **Exibir Informações**: mostra o valor de cada atributo
- [ ] `EXI-02` **Exibir Estado Atual**: mostra o estado para os 4 atributos abaixo
- [ ] `EXI-03` Os estados devem ser representados com **Enum**

| Atributo | Estado | Regra |
|---|---|---|
| Integridade | Operacional | > 70 |
| Integridade | Atenção | 40 ≤ x ≤ 70 |
| Integridade | Crítico | 0 < x < 40 |
| Integridade | Desativado | = 0 |
| Bateria | Bateria Baixa | < 50 |
| Bateria | Carregado | ≥ 50 |
| Lubrificação | Ressecado | < 50 |
| Lubrificação | Lubrificado | ≥ 50 |
| Estabilidade | Instável | < 50 |
| Estabilidade | Estável | ≥ 50 |

---

## 4. Modificador de nível

| Nível | 0–9 | 10–19 | 20–29 | 30–39 | 40–49 | 50–59 | 60–69 | 70–79 | 80–89 | 90–99 |
|---|---|---|---|---|---|---|---|---|---|---|
| Mod | 0 | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 |

(ou seja, `mod = nivel / 10`)

- [ ] `MODN-01` **Consumo** (valores negativos de Bateria, Lubrificação ou Estabilidade nas tabelas): o modificador **soma** ao custo
- [ ] `MODN-02` **Ganho de Experiência**: o modificador **subtrai** da recompensa
- [ ] `MODN-03` **Ganhos** de Bateria, Lubrificação e Estabilidade (positivos): **sem** modificador
- [ ] `MODN-04` O **desgaste por turno não** sofre modificador

**Exemplos para testar:**
- Falcão treinando (−25 Bat, −15 Lub): nível 8 → −25/−15 · nível 14 → −26/−16 · nível 27 → −27/−17
- Holo treinando (+35 XP): nível 8 → +35 · nível 14 → +34 · nível 95 → +26

---

## 5. Atividades

**Regras comuns a todas:**
- [ ] `ATV-01` Só androides **ativos** (Integridade > 0) fazem atividades
- [ ] `ATV-02` Se um requisito não for atendido, o sistema **informa o motivo** e a atividade **não acontece**
- [ ] `ATV-03` Atividade feita com sucesso = **1 unidade de tempo**. Atividade recusada **não conta**

### 5.1 Treinar no Circuito
- [ ] `TRE-01` Requisitos: Integridade > 40 · Bateria ≥ 20 · Lubrificação ≥ 20

| Modelo | XP | Bateria | Lubrificação |
|---|---|---|---|
| Falcão | +45 | −25 | −15 |
| Holo | +35 | −25 | −10 |
| Sentinela | +25 | −10 | −10 |
| Nautilus | +35 | −15 | −15 |
| Titã | +40 | −15 | −25 |

### 5.2 Mapear Setor
- [ ] `MAP-01` Requisitos: Integridade > 20 · Bateria ≥ 15 · Lubrificação ≥ 15

| Modelo | XP | Bateria | Lubrificação | Estabilidade |
|---|---|---|---|---|
| Falcão | +25 | −15 | −10 | +5 |
| Holo | +20 | −20 | −5 | +10 |
| Sentinela | +15 | −5 | −5 | +5 |
| Nautilus | +20 | −10 | −10 | +5 |
| Titã | +25 | −10 | −15 | **−5** (perde estabilidade) |

### 5.3 Executar Diagnóstico
- [ ] `DIA-01` Requisitos: Integridade > 20 · Bateria ≥ 50 · Lubrificação ≥ 50

| Modelo | Estabilidade | Bateria | Lubrificação |
|---|---|---|---|
| Falcão | +20 | −10 | −5 |
| Holo | +35 | −10 | −5 |
| Sentinela | +15 | −5 | −5 |
| Nautilus | +25 | −10 | −5 |
| Titã | +15 | −5 | −10 |

### 5.4 Lubrificar
- [ ] `LUB-01` Requisitos: Integridade > 0 · Lubrificação < 90 · insumo **compatível** com o modelo · pelo menos **1 unidade** no almoxarifado
- [ ] `LUB-02` Cada lubrificação **retira 1 unidade** do insumo
- [ ] `LUB-03` Compatibilidade **exatamente igual à tabela, sem herança**

| Insumo (enum CSV) | Lubrificação | Modelos compatíveis |
|---|---|---|
| Óleo Sintético Leve (`OLEO_SINTETICO`) | +20 | Falcão, Sentinela (**NÃO** Falcão Orbital) |
| Óleo de Aviação (`OLEO_AVIACAO`) | +35 | Falcão, Falcão Orbital |
| Lubrificante de Grafite (`LUBRIFICANTE_GRAFITE`) | +20 | Holo, Falcão Orbital |
| Óleo de Silicone (`OLEO_SILICONE`) | +35 | Holo, Nautilus |
| Graxa de Lítio (`GRAXA_LITIO`) | +20 | Sentinela, Titã |
| Graxa de Alta Pressão (`GRAXA_ALTA_PRESSAO`) | +35 | Titã, Nautilus |
| Kit de Manutenção Completo (`KIT_MANUTENCAO`) | +50 | Todos |

### 5.5 Recarregar
- [ ] `REC-01` Requisitos: Integridade > 0 · Bateria < 90
- [ ] `REC-02` **Não pode recarregar 2 vezes seguidas**: entre duas recargas, o androide precisa fazer outra atividade

| Modelo | Bateria |
|---|---|
| Falcão | +30 |
| Holo | +40 |
| Sentinela | +20 |
| Nautilus | +35 |
| Titã | +20 |

### 5.6 Disputar Competição de Robótica
- [ ] `COM-01` Requisitos: Integridade > 40 · Bateria ≥ 50 · Lubrificação ≥ 50
- [ ] `COM-02` Nível **múltiplo de 15 e > 0** (15, 30, 45…)
- [ ] `COM-03` **Uma única vez por nível** (controlar se já disputou a competição daquele nível)

| Modelo | XP | Bateria | Lubrificação | Estabilidade |
|---|---|---|---|---|
| Falcão | +70 | −30 | −20 | +10 |
| Holo | +55 | −35 | −15 | +15 |
| Sentinela | +50 | −15 | −15 | +5 |
| Nautilus | +60 | −20 | −20 | +10 |
| Titã | +65 | −20 | −25 | **−10** |

### 5.7 Atualizar Firmware (automático)
- [ ] `FIR-01` Executado **automaticamente** ao subir de nível (100 de XP)
- [ ] `FIR-02` **NÃO pode ser chamado diretamente**, nem pelo menu nem por outras classes (visibilidade `private`/encapsulamento). Isso precisa ser justificado no ADR 3
- [ ] `FIR-03` Os benefícios respeitam o limite de 99

| Modelo | Benefício |
|---|---|
| Falcão (e Falcão Orbital) | +5 Bateria |
| Holo | +5 Estabilidade |
| Sentinela | +5 Lubrificação |
| Nautilus | +3 Bateria e +3 Estabilidade |
| Titã | +5 Bateria |

---

## 6. Habilidades especiais (Interfaces)

| Interface | Modelos | Método | Efeito |
|---|---|---|---|
| `Voador` | Falcão, Falcão Orbital | `voar()` | +10 Estabilidade |
| `Holografico` | Holo | `projetarHolograma()` | +10 Estabilidade |
| `Submersivel` | Nautilus | `submergir()` | +10 Estabilidade |
| `AutoReparavel` | Titã | `executarAutoReparo()` | +30 Lubrificação |
| `Autodidata` | Falcão Orbital | `aprenderPorReforco()` | +40 Experiência (pode disparar firmware) |

- [ ] `HAB-01` As 5 habilidades foram implementadas, com **esses nomes de método**
- [ ] `HAB-02` São interfaces, e um modelo pode implementar mais de uma (o Falcão Orbital tem Voador + Autodidata)
- [ ] `HAB-03` Exige androide **ativo** (Integridade > 0)
- [ ] `HAB-04` Usar uma habilidade **conta como atividade** (1 unidade de tempo)
- [ ] `HAB-05` `aprenderPorReforco()`: **1 vez por faixa de 10 níveis** (0–9, 10–19, 20–29…)
- [ ] `HAB-06` Opção de menu "Usar Habilidade Especial" que só oferece/aceita habilidades que o modelo possui

---

## 7. Passagem do tempo

- [ ] `TMP-01` Cada atividade com sucesso de **qualquer** androide = 1 unidade de tempo:
  Treinar, Mapear, Diagnóstico, Lubrificar, Recarregar, Competição, Habilidade Especial
- [ ] `TMP-02` **Não** consomem tempo: consulta, cadastro, remoção, importação, exportação, reposição do almoxarifado, atividades recusadas
- [ ] `TMP-03` **1 turno = 5 unidades de tempo**
- [ ] `TMP-04` No fim de cada turno, **todos os androides ativos** sofrem desgaste (mesmo os que não participaram)
- [ ] `TMP-05` O desgaste **não** usa o modificador de nível
- [ ] `TMP-06` Depois do desgaste, recalcular a Integridade. Se Bateria, Lubrificação ou Estabilidade chegar a 0, **desativar imediatamente**

| Modelo | Bateria | Lubrificação | Estabilidade |
|---|---|---|---|
| Falcão (e Orbital) | −5 | −4 | −2 |
| Holo | −8 | −2 | −3 |
| Sentinela | −2 | −2 | −2 |
| Nautilus | −4 | −3 | −2 |
| Titã | −3 | −6 | −1 |

---

## 8. Almoxarifado (estoque)

- [ ] `EST-01` Na inicialização, carregar as quantidades de `dados/estoque.csv`
- [ ] `EST-02` Lubrificar retira 1 unidade
- [ ] `EST-03` Sem unidade disponível: **informar o usuário sem encerrar o programa**
- [ ] `EST-04` **Repor Almoxarifado**: todo insumo com **< 3** unidades recebe **+5**. Os que têm ≥ 3 não mudam
- [ ] `EST-05` Reposição **não** consome tempo

**Exemplo para testar a reposição:**

| Insumo | Antes | Depois |
|---|---|---|
| Óleo Sintético Leve | 2 | 7 |
| Óleo de Aviação | 0 | 5 |
| Lubrificante de Grafite | 6 | 6 |
| Óleo de Silicone | 3 | 3 |
| Graxa de Lítio | 1 | 6 |
| Graxa de Alta Pressão | 8 | 8 |
| Kit de Manutenção Completo | 4 | 4 |

---

## 9. Estatísticas (mínimo obrigatório)

- [ ] `STA-01` Total de androides **criados durante a execução** (incluindo os removidos). Candidato natural a atributo `static`
- [ ] `STA-02` Quantidade de androides por modelo
- [ ] `STA-03` Androide com **maior** nível e androide com **menor** nível
- [ ] `STA-04` Quantidade de androides **ativos**
- [ ] `STA-05` Quantidade de androides **desativados**
- [ ] `STA-06` **Turno atual** e unidades de tempo já usadas no turno
- [ ] `STA-07` Quantidade atual de cada insumo
- [ ] `STA-08` Dados **consistentes durante toda a execução** (ex.: depois de remover, importar ou desativar)
- [ ] `STA-09` (opcional) Estatísticas extras, que contam para criatividade

---

## 10. Arquivos CSV

### 10.1 Regras gerais
- [ ] `CSV-01` Separador **`;`**, codificação **UTF-8**, **primeira linha = cabeçalho**
- [ ] `CSV-02` **Proibido** JSON e bibliotecas externas. Usar só `java.io` / `java.nio.file`

### 10.2 Entrada (somente leitura)
- [ ] `CSV-03` `dados/androides.csv` e `dados/estoque.csv` **nunca** são modificados, nem à mão nem pelo programa
- [ ] `CSV-04` O código deve funcionar com **outros arquivos no mesmo formato** (o professor pode trocar os arquivos na avaliação)

Formato `androides.csv` (também usado na importação e na exportação):
```
modelo;nome;idade;nivel;experiencia;bateria;lubrificacao;estabilidade
FALCAO;Ventania;3;14;35;80;70;65
HOLO;Lumen;2;8;50;60;75;90
```
Formato `estoque.csv`:
```
insumo;quantidade
OLEO_SINTETICO;2
OLEO_AVIACAO;0
```
- Modelos válidos: `FALCAO`, `FALCAO_ORBITAL`, `HOLO`, `SENTINELA`, `NAUTILUS`, `TITA`
- Insumos válidos: `OLEO_SINTETICO`, `OLEO_AVIACAO`, `LUBRIFICANTE_GRAFITE`, `OLEO_SILICONE`, `GRAXA_LITIO`, `GRAXA_ALTA_PRESSAO`, `KIT_MANUTENCAO`

### 10.3 Linhas inválidas
- [ ] `CSV-05` Ignorar a linha quando houver:
  - [ ] modelo/insumo desconhecido
  - [ ] número mal formatado
  - [ ] valor fora dos limites
  - [ ] quantidade errada de colunas
- [ ] `CSV-06` Informar ao usuário **qual linha** foi ignorada e **por quê**
- [ ] `CSV-07` Continuar lendo as demais linhas normalmente

### 10.4 Saída (sempre arquivo novo)
- [ ] `CSV-08` Exportações vão para a pasta `saida/`, que deve ser **criada se não existir**
- [ ] `CSV-09` **Nunca** sobrescrever arquivo existente nem escrever nos arquivos de entrada
- [ ] `CSV-10` Exportar Androides → `saida/androides_AAAAMMDD_HHMMSS.csv`, **no mesmo formato** de `androides.csv` (para poder reimportar)
- [ ] `CSV-11` Exportar Estatísticas → `saida/estatisticas_AAAAMMDD_HHMMSS.csv`, colunas `indicador;valor`
- [ ] `CSV-12` Se o nome já existir (mesmo segundo), adicionar sufixo `_2`, `_3`, …
- [ ] `CSV-13` Dados de controle (ex.: já disputou a competição do nível) **não precisam** ser exportados

---

## 11. Menu: ações obrigatórias

- [ ] `MEN-01` Cadastrar Androide
- [ ] `MEN-02` Listar Androides Cadastrados
- [ ] `MEN-03` Remover Androide
- [ ] `MEN-04` Exibir Informações do Androide
- [ ] `MEN-05` Exibir Estado Atual do Androide
- [ ] `MEN-06` Treinar no Circuito
- [ ] `MEN-07` Mapear Setor
- [ ] `MEN-08` Executar Diagnóstico
- [ ] `MEN-09` Lubrificar
- [ ] `MEN-10` Recarregar
- [ ] `MEN-11` Disputar Competição de Robótica
- [ ] `MEN-12` Usar Habilidade Especial
- [ ] `MEN-13` Repor Almoxarifado
- [ ] `MEN-14` Exibir Estatísticas
- [ ] `MEN-15` Exportar Estatísticas (CSV)
- [ ] `MEN-16` Importar Androides (CSV), sem criar duplicados
- [ ] `MEN-17` Exportar Androides (CSV)
- [ ] `MEN-18` Encerrar Sistema

O grupo escolhe o formato de interação, desde que **todas** essas ações sejam possíveis. Usabilidade conta nota: mensagens claras e informativas.

---

## 12. Conceitos de OO obrigatórios

Uso **coerente com a modelagem**, não colocado só para cumprir tabela:

- [ ] `OO-01` Pacotes (**mais de 1**)
- [ ] `OO-02` Encapsulamento (acesso e modificação só por métodos)
- [ ] `OO-03` Herança
- [ ] `OO-04` Classes abstratas
- [ ] `OO-05` Interfaces
- [ ] `OO-06` Polimorfismo
- [ ] `OO-07` Enumeradores (Enum)
- [ ] `OO-08` Sobrescrita de `equals` e `hashCode`
- [ ] `OO-09` Métodos e atributos estáticos
- [ ] `OO-10` Coleções Java
- [ ] `OO-11` Tratamento de exceções
- [ ] `OO-12` Leitura de arquivos (CSV)
- [ ] `OO-13` Escrita de arquivos (CSV)

---

## 13. Tratamento de erros

- [ ] `ERR-01` O sistema **nunca encerra** por entrada inválida, seja digitada ou vinda de arquivo
- [ ] `ERR-02` Situações excepcionais são tratadas, **informam o problema** e **permitem nova tentativa**
- [ ] `ERR-03` Testar: letra onde se espera número, opção fora do menu, nome de androide inexistente, arquivo de importação inexistente, linha vazia, CSV com colunas a mais ou a menos

---

## 14. ADRs (Architecture Decision Records)

- [ ] `ADR-01` Ficam em `docs/` (o Anexo A cita `docs/adr/`, ver ambiguidades), **1 arquivo `.md` por decisão**
- [ ] `ADR-02` Nome: `NNNN-titulo-curto.md` (ex.: `0001-hierarquia-de-modelos.md`)
- [ ] `ADR-03` **Máximo 1 página** cada, seguindo o modelo do Anexo A
- [ ] `ADR-04` **Mínimo 7 ADRs** = 4 obrigatórios + 1 livre por integrante
- [ ] `ADR-05` Cada ADR tem **autor principal** e **revisor**, que devem ser pessoas diferentes
- [ ] `ADR-06` Cada integrante é **autor principal de ≥ 2** ADRs e **revisor de ≥ 1**
- [ ] `ADR-07` Os ADRs descrevem decisões **reais**, coerentes com o código, e discutem alternativas e consequências com honestidade

### ADRs obrigatórios
- [ ] `ADR-O1` **Hierarquia de modelos**: classe abstrata, organização dos modelos, como o Falcão Orbital reaproveita o Falcão
- [ ] `ADR-O2` **Habilidades especiais**: como as interfaces foram modeladas e como a regra "1 vez por faixa de 10 níveis" é controlada
- [ ] `ADR-O3` **Passagem do tempo**: quem conta as unidades, como o desgaste é aplicado e como se **garante que Atualizar Firmware não é chamado diretamente**
- [ ] `ADR-O4` **Arquivos CSV**: leitura e escrita sem bibliotecas externas, geração dos nomes de saída, tratamento de linhas inválidas. **Foi possível criar um leitor genérico?**

### ADRs livres (1 por integrante)
- [ ] `ADR-L1` Integrante 1: ____________
- [ ] `ADR-L2` Integrante 2: ____________
- [ ] `ADR-L3` Integrante 3: ____________

### Modelo (Anexo A)
```markdown
# ADR NNNN – Título curto da decisão

Status: Proposta | Aceita | Substituída pelo ADR NNNN
Data: AAAA-MM-DD
Autor principal: Nome (matrícula)
Revisor: Nome (matrícula)

## Contexto
Que problema ou regra do enunciado motivou esta decisão?

## Decisão
O que foi decidido? Seja específico: classes, interfaces, pacotes.

## Alternativas consideradas
Quais outras opções foram avaliadas e por que foram descartadas?

## Consequências
O que melhora, o que piora e qual o impacto nos princípios SOLID.

## Classes e pacotes afetados
Lista das classes e pacotes envolvidos.
```

### Planilha de distribuição de ADRs (preencher)
| ADR | Título | Autor | Revisor |
|---|---|---|---|
| 0001 | Hierarquia de modelos | | |
| 0002 | Habilidades especiais | | |
| 0003 | Passagem do tempo | | |
| 0004 | Arquivos CSV | | |
| 0005 | (livre) | | |
| 0006 | (livre) | | |
| 0007 | (livre) | | |

---

## 15. Autoria

- [ ] `AUT-01` **Toda classe** tem `@author` no Javadoc da classe
- [ ] `AUT-02` `docs/AUTORIA.md` (modelo do Anexo B) lista, **para cada integrante**:
  - [ ] classes e pacotes que implementou
  - [ ] parte do diagrama UML que modelou
  - [ ] ADRs de que foi autor ou revisor
  - [ ] funcionalidades pelas quais foi responsável
- [ ] `AUT-03` `AUTORIA.md`, as tags `@author` e os ADRs são **coerentes entre si e com o código**

### Modelo (Anexo B)
```markdown
# Autoria do grupo MAT1-MAT2-MAT3
## Nome (matrícula)
- Classes e pacotes: ...
- Diagrama UML: ...
- ADRs: autor dos ADRs ...; revisor do ADR ...
- Funcionalidades: ...
```

---

## 16. Diagrama UML

- [ ] `UML-01` Diagrama de classes em **PDF ou PNG** dentro do `.zip`
- [ ] `UML-02` **Reflete o que foi desenvolvido** (atualizar no fim do projeto)
- [ ] `UML-03` Legível e seguindo as convenções UML (visibilidade, abstratas, interfaces, enums, herança, realização, associações)
- [ ] `UML-04` Os 3 integrantes participaram, e isso está registrado no `AUTORIA.md`

---

## 17. Critérios de avaliação (o que o professor vai olhar)

- [ ] **Conhecimento**: na apresentação, **cada integrante fará uma modificação no código ao vivo**, possivelmente em parte que não é sua. Quem não souber explicar fica com **nota zero**, mesmo com o código funcionando
- [ ] **Clareza e organização**: indentação, formatação, legibilidade, UML fiel ao código
- [ ] **Nomenclatura**: nomes significativos, convenções (camelCase em atributos e métodos, PascalCase em classes, UPPER_CASE em constantes e enums)
- [ ] **Divisão em classes e pacotes**: lógica, representando o domínio
- [ ] **SOLID** aplicado
- [ ] **Encapsulamento**: acesso e modificação só por métodos
- [ ] **Funcionalidade**: todos os requisitos funcionando
- [ ] **Usabilidade do console**: menus intuitivos, mensagens claras
- [ ] **ADRs**: decisões reais, alternativas e consequências honestas
- [ ] **Participação e autoria**: a nota pode ser individualizada
- [ ] **Criatividade**: algo além do básico, com a "essência" do grupo

---

## ⚠️ Ambiguidades e pontos para o grupo decidir

Itens que o PDF não define com precisão. Decidam, registrem em ADR e, se for o caso, mandem e-mail para o professor (marcelo.machado@ufjf.br):

1. **Pasta dos ADRs**: a seção de ADR diz `docs/`, mas o Anexo A diz `docs/adr/`. Usar `docs/adr/` e deixar o `AUTORIA.md` em `docs/` provavelmente atende os dois, mas vale confirmar.
2. **`aprenderPorReforco()` e modificador de nível**: o texto diz "soma 40 à Experiência" imediatamente. Não fica claro se o modificador subtrai desses 40.
3. **Recarregar "duas vezes seguidas"**: provavelmente vale por androide, ou seja, o mesmo androide precisa fazer outra atividade entre duas recargas. Usar habilidade especial conta como "outra atividade"?
4. **Ordem desgaste × atividade**: o desgaste acontece logo depois da 5ª atividade do turno? Androide desativado no meio do turno conta para algo?
5. **Faixa do Autodidata ao subir de nível**: se o androide sobe de faixa (ex.: de 9 para 10), a habilidade fica liberada de novo. Definir onde guardar a "última faixa usada".
6. **Remover androide**: escolher por nome ou por índice? Nomes podem se repetir com atributos diferentes, porque só é duplicado quando **todos** os atributos são iguais.
7. **`equals`/`hashCode` com estado mutável**: dois androides que ficam com atributos idênticos depois de atividades passam a ser "iguais". Cuidado ao usar `HashSet`/`HashMap` com objetos mutáveis. Bom tema para um ADR livre.
8. **Validação de limites na importação**: "valor fora dos limites" inclui nível > 99, XP > 99, atributos > 99 ou < 0, idade negativa. Definir os limites de idade.
9. **Insumo ausente no `estoque.csv`**: decidir se começa com 0.
