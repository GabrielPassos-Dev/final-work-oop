# ADR 0001 – Hierarquia de modelos de androides

Status: Aceita
Data: 2026-12-06
Autor principal: Gabriel Passos (202535024)
Revisor: Lucas Nascimento (202535012)

## Contexto
O sistema deve suportar seis modelos concretos de androide (`Falcão`, `Falcão Orbital`, `Holo`, `Sentinela`, `Nautilus` e `Titã`), sem permitir instâncias genéricas de `Androide`. Além disso, `Falcão Orbital` deve compartilhar integralmente as características e os valores das tabelas de atividades de `Falcão`, acrescentando habilidades próprias, mas sem herdar a compatibilidade de insumos.

## Decisão
A classe `Androide` (pacote `br.ufjf.dcc.androide`) foi definida como `abstract`, concentrando os atributos encapsulados, validações de faixa (0–99), cálculo dinâmico de integridade, lógica de subida de nível, modificador de nível, `equals`/`hashCode` e métodos `final` para execução das atividades (`treinarCircuito`, `mapearSetor`, `executarDiagnostico`, `disputarCompeticao`, `recarregar`, `lubrificar`).

Para os valores específicos de cada modelo, `Androide` define métodos `abstract protected` que retornam o `record` protegido `Efeito` (`efeitoTreino`, `efeitoMapeamento`, `efeitoDiagnostico`, `efeitoCompeticao`, `desgastePorTurno`, `beneficioFirmware`) e `valorRecarga`. A criação de instâncias ocorre via fábrica estática `Androide.criar(...)` a partir do enum `Modelo`.

As classes concretas `Falcao`, `Holo`, `Sentinela`, `Nautilus` e `Tita` estendem `Androide` com construtores `package-private` (para forçar criação via fábrica) e `protected` (para permitir extensão). `FalcaoOrbital` estende `Falcao`, passando `Modelo.FALCAO_ORBITAL` no `super(...)`, herdando todos os métodos de tabela sem reescrevê-los. A compatibilidade de insumos fica fora da hierarquia de herança, associada diretamente ao enum `Modelo` dentro de `br.ufjf.dcc.oficina.Insumo`.

## Alternativas consideradas
- **Classe concreta única `Androide` com tabelas em `Map` ou `switch`**: descartada por reduzir o uso de herança e polimorfismo exigidos e concentrar dados de todos os modelos em um único arquivo.
- **`FalcaoOrbital` estendendo `Androide` diretamente**: descartada porque duplicaria todas as tabelas de `Falcao`, dificultando manutenção caso valores base mudem.

## Consequências
+ Aplicação do padrão *Template Method* em `Androide`, garantindo OCP e evitando duplicação das regras de negócio entre os seis modelos.
+ Reaproveitamento integral de `Falcao` por `FalcaoOrbital` mantendo a independência na compatibilidade de insumos via `Insumo.compativelCom(Modelo)`.
- A inclusão de um novo modelo requer criar uma subclasse, adicioná-lo ao enum `Modelo` e atualizar o `switch` em `Androide.criar(...)`.

## Classes e pacotes afetados
`br.ufjf.dcc.androide.Androide`, `br.ufjf.dcc.androide.Modelo`, `br.ufjf.dcc.androide.Falcao`, `br.ufjf.dcc.androide.FalcaoOrbital`, `br.ufjf.dcc.androide.Holo`, `br.ufjf.dcc.androide.Sentinela`, `br.ufjf.dcc.androide.Nautilus`, `br.ufjf.dcc.androide.Tita`, `br.ufjf.dcc.oficina.Insumo`
