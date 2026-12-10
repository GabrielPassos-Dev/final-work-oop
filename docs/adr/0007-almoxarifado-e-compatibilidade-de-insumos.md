# ADR 0007 - Almoxarifado como instância e compatibilidade de insumos no enum

Status: Proposta
Data: 2026-12-10
Autor principal: Gabriel Passos (202535024)
Revisor: Lucas Nascimento (202535012)

## Contexto
Lubrificar exige que o androide esteja ativo, com lubrificação abaixo de 90, que o insumo seja compatível com o modelo e que exista pelo menos 1 unidade no almoxarifado; cada lubrificação retira 1 unidade. A compatibilidade segue exatamente a tabela do enunciado e **não é herdada**: `FALCAO_ORBITAL` não usa `OLEO_SINTETICO`, mesmo estendendo `Falcao`. O estoque inicial vem de `dados/estoque.csv` e a reposição soma 5 aos insumos com menos de 3 unidades.

Na primeira versão, `Almoxarifado` era uma classe com `EnumMap` e métodos `static`, o ganho de lubrificação e a compatibilidade ficavam em `switch` dentro dela, e o próprio `Androide` consultava o estoque ao ser lubrificado.

## Decisão
- **`oficina.Insumo` (enum) guarda seus próprios dados:** cada constante recebe no construtor o ganho de lubrificação e a lista de modelos compatíveis (`Modelo...` guardado em um `Set<Modelo>` imutável). Ela expõe `getGanhoLubrificacao()` e `compativelCom(Modelo)`. O `KIT_MANUTENCAO` usa `Modelo.values()`, ou seja, todos os modelos.
- **`oficina.Almoxarifado` deixa de ser estático:** é um objeto com um `EnumMap<Insumo, Integer>` privado e só cuida de quantidades (`getQuantidade`, `temEstoque`, `retirar`, `repor`, `carregarEstoque`). As regras de reposição são as constantes `LIMITE_REPOSICAO = 3` e `QUANTIDADE_REPOSICAO = 5`.
- **`Androide.lubrificar(Insumo)` não conhece o estoque:** valida apenas as regras do próprio androide (ativo, lubrificação < 90, `insumo.compativelCom(modelo)`) e aplica o ganho.
- **`oficina.Oficina` coordena o fluxo** em `lubrificar(androide, insumo)`: verifica `temEstoque`, chama `androide.lubrificar(insumo)`, só então chama `almoxarifado.retirar(insumo)` e `passarTempo()`. Se qualquer passo lança exceção, o estoque não é alterado e o tempo não passa.

## Alternativas consideradas
- **Manter `Almoxarifado` estático (versão anterior):** descartada porque o estado global pode ser alterado de qualquer classe, dificulta reiniciar o estoque e esconde a dependência da `Oficina`.
- **Compatibilidade e ganho em `switch` no `Almoxarifado` (versão anterior):** descartada porque os dados do insumo ficavam separados do próprio insumo. Um insumo novo exigia mexer em vários `switch`.
- **Compatibilidade nas subclasses de `Androide` (ex.: método `insumosAceitos()`):** descartada porque `FalcaoOrbital` herdaria os insumos de `Falcao`, contrariando a regra de que a compatibilidade não é herdada.
- **`Androide` consultar e retirar o estoque (versão anterior):** descartada porque o androide passaria a depender do almoxarifado e a acumular a responsabilidade de controlar o estoque.

## Consequências
+ **SRP:** `Insumo` descreve o insumo, `Almoxarifado` conta unidades, `Androide` aplica a lubrificação e `Oficina` coordena.
+ **OCP:** um insumo novo exige apenas uma nova constante no enum, com ganho e modelos.
+ Encapsulamento: só o `Almoxarifado` altera quantidades, e o estoque só é retirado depois de a lubrificação dar certo.
- O pacote `androide` usa `oficina.Insumo`, e `oficina.Insumo` usa `androide.Modelo`, criando dependência nos dois sentidos entre os pacotes.
- Chamar `androide.lubrificar(insumo)` diretamente, sem passar pela `Oficina`, lubrifica sem baixar o estoque e sem consumir tempo.
- A existência de estoque é verificada duas vezes (`Oficina` e `Almoxarifado.retirar`), uma redundância mantida por segurança.

## Classes e pacotes afetados
`br.ufjf.dcc.oficina.Insumo`, `br.ufjf.dcc.oficina.Almoxarifado`, `br.ufjf.dcc.oficina.Oficina`, `br.ufjf.dcc.androide.Androide`, `br.ufjf.dcc.androide.Modelo`, `br.ufjf.dcc.arquivo.EstoqueCsv`
