# ADR 0002 – Modelagem das habilidades especiais

Status: Aceita
Data: 2026-12-06
Autor principal: Daniel Behrensdorf (202535003)
Revisor: Gabriel Passos (202535024)

## Contexto
Cada modelo de androide possui no máximo uma habilidade especial própria (`Voador`, `Holografico`, `Submersivel`, `AutoReparavel`), enquanto `FalcaoOrbital` acumula duas (`Voador` e `Autodidata`) e `Sentinela` não possui nenhuma. A habilidade `aprenderPorReforco()` de `Autodidata` só pode ser executada uma vez por faixa de 10 níveis (0–9, 10–19, …), exige que o androide esteja ativo e conta como atividade para a passagem do tempo.

## Decisão
Cada habilidade especial foi modelada como uma interface isolada no pacote `br.ufjf.dcc.habilidade`: `Voador` (`voar()`), `Holografico` (`projetarHolograma()`), `Submersivel` (`submergir()`), `AutoReparavel` (`executarAutoReparo()`) e `Autodidata` (`aprenderPorReforco()`). Cada subclasse implementa somente as interfaces compatíveis com seu modelo (`FalcaoOrbital` herda `Voador` de `Falcao` e implementa `Autodidata`).

Em `Androide`, o método `protected final void aplicarHabilidade(String habilidade, Efeito efeito)` valida se o androide está ativo (`exigirAtivo`) e aplica o efeito correspondente. Em `FalcaoOrbital`, o controle "uma vez por faixa de 10 níveis" é mantido pelo atributo privado `ultimaFaixaDeAprendizado` (iniciado em `-1`): ao chamar `aprenderPorReforco()`, calcula-se `faixaAtual = getNivel() / TAMANHO_FAIXA` (`TAMANHO_FAIXA = 10`); se `faixaAtual == ultimaFaixaDeAprendizado`, lança-se `HabilidadeIndisponivelException`; caso contrário, executa-se `aplicarHabilidade` com `XP_APRENDIZADO = 40` e atualiza-se `ultimaFaixaDeAprendizado = faixaAtual`.

Na camada `oficina.Oficina`, métodos específicos recebem diretamente cada interface, e a interface de console (`ui.InterfaceOficina`) utiliza `instanceof` para exibir apenas as habilidades suportadas pelo androide escolhido.

## Alternativas consideradas
- **Interface única `HabilidadeEspecial` com método genérico ou múltiplos métodos**: descartada por violar o *Interface Segregation Principle* (ISP), obrigando modelos a conhecerem ou implementarem habilidades que não possuem.
- **Armazenar faixas já usadas em um `Set<Integer>`**: descartada por complexidade desnecessária, já que o nível nunca diminui e basta registrar a última faixa utilizada.

## Consequências
+ Forte aderência ao ISP e ao polimorfismo por interfaces, permitindo composição múltipla natural em `FalcaoOrbital`.
+ Controle simples (`O(1)`) e encapsulado da regra por faixa em `FalcaoOrbital`.
- Como `aprenderPorReforco()` usa `aplicarHabilidade` (que delega a `aplicarAtividade`), o ganho de +40 XP passa pelo modificador de nível (`40 - nivel / 10`), em vez de somar 40 pontos fixos em qualquer nível.

## Classes e pacotes afetados
`br.ufjf.dcc.habilidade.*` (`Voador`, `Holografico`, `Submersivel`, `AutoReparavel`, `Autodidata`), `br.ufjf.dcc.androide.*` (`Androide`, `Falcao`, `FalcaoOrbital`, `Holo`, `Nautilus`, `Tita`), `br.ufjf.dcc.exceptions.HabilidadeIndisponivelException`, `br.ufjf.dcc.oficina.Oficina`, `br.ufjf.dcc.ui.InterfaceOficina`
