# ADR 0005 – Interface de console, seleção por índice e estatísticas

Status: Aceita
Data: 2026-12-09
Autor principal: Lucas Nascimento (202535012)
Revisor: Daniel Behrensdorf (202535003)

## Contexto
O sistema deve disponibilizar via console todas as 18 ações do menu, jamais encerrar por entradas inválidas digitadas pelo usuário ou lidas de arquivos, exibir estatísticas consistentes da oficina (e exportá-las em CSV) e permitir selecionar androides individualmente mesmo quando dois registros compartilharem o mesmo nome (pois a igualdade de `Androide` considera todos os 8 atributos).

## Decisão
A camada de apresentação foi isolada no pacote `br.ufjf.dcc.ui`, composta por duas classes:
- **`LeitorTerminal`**: encapsula o `Scanner` e realiza leitura validada em laço (`lerTextoNaoVazio`, `lerInteiro`, `lerInteiroNoIntervalo`, `lerInteiroNaoNegativo`), capturando `NumberFormatException` e permitindo nova tentativa sem encerrar o programa.
- **`InterfaceOficina`**: apresenta o menu das 18 ações, delega todas as regras de negócio para a fachada `Oficina` e envolve ações/habilidades em `try/catch (RuntimeException)` para exibir o motivo da recusa e continuar a execução. Para operar sobre um androide, o usuário escolhe pelo índice exibido na listagem da frota (`Frota.listar()`).

As estatísticas são calculadas em um ponto único (`Oficina.gerarEstatisticas()`), utilizando métricas de `Frota` e `Almoxarifado`, e reaproveitadas tanto na exibição em tela quanto na exportação via `EstatisticasCsv`.

## Alternativas consideradas
- **Busca e seleção de androides pelo nome digitado**: descartada porque androides diferentes podem ter o mesmo nome com idade, nível ou estado distintos, gerando ambiguidade.
- **Manter uma classe separada na camada `ui` recalculando estatísticas**: descartada por duplicar a lógica de `Oficina.gerarEstatisticas()` e `Frota`, aumentando o código sem ganho funcional.

## Consequências
+ Separação clara entre interface de texto (`ui`) e regras de domínio (`oficina`, `androide`), respeitando o *Single Responsibility Principle* (SRP).
+ Código mais enxuto e fonte única de verdade para as estatísticas exibidas no console e gravadas em `saida/estatisticas_*.csv`.
- A seleção por índice depende de listagem numérica interativa no terminal, não sendo voltada a scripts não interativos.

## Classes e pacotes afetados
`br.ufjf.dcc.Main`, `br.ufjf.dcc.ui.InterfaceOficina`, `br.ufjf.dcc.ui.LeitorTerminal`, `br.ufjf.dcc.oficina.Oficina`, `br.ufjf.dcc.oficina.Frota`, `br.ufjf.dcc.arquivo.EstatisticasCsv`
