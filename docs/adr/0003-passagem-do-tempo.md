# ADR 0003 – Passagem do tempo e atualização automática de firmware

Status: Aceita
Data: 2026-12-06
Autor principal: Gabriel Passos (202535024)
Revisor: Daniel Behrensdorf (202535003)

## Contexto
Toda atividade realizada com sucesso por qualquer androide consome 1 unidade de tempo; ações administrativas, consultas e atividades recusadas não consomem tempo. A cada 5 unidades de tempo fecha-se um turno, aplicando desgaste natural (sem modificador de nível) a todos os androides ativos. Além disso, `Atualizar Firmware` deve ocorrer automaticamente ao subir de nível e nunca pode ser chamado diretamente pelo menu ou por outras classes.

## Decisão
A orquestração temporal foi atribuída exclusivamente à classe `br.ufjf.dcc.oficina.Oficina`, que mantém os atributos privados `turno` (iniciado em `1`), `unidadesNoTurno` (iniciado em `0`) e a constante `UNIDADES_POR_TURNO = 5`. Todos os métodos de atividades e habilidades em `Oficina` executam primeiro a operação no androide; apenas se não houver exceção é invocado o método `private void passarTempo()`.

Quando `unidadesNoTurno == UNIDADES_POR_TURNO`, `passarTempo()` percorre `frota.listar()`, chama `a.sofrerDesgaste()` (que aplica `desgastePorTurno()` sem modificador via `aplicarSemModificador`), incrementa `turno` e zera `unidadesNoTurno`. A integridade é calculada dinamicamente em `Androide.getIntegridade()`, desativando imediatamente o androide (`isAtivo() == false`) caso bateria, lubrificação ou estabilidade cheguem a zero.

Para impedir chamadas diretas à atualização de firmware, o método `atualizarFirmware()` em `Androide` foi declarado `private`, sendo invocado exclusivamente dentro do método `private void ganharExperiencia(int quantidade)` sempre que `experiencia >= 100` e `nivel < 99`.

## Alternativas consideradas
- **Contador estático de tempo em `Androide`**: descartado por misturar estado global da oficina na entidade individual e violar o *Single Responsibility Principle* (SRP).
- **Método `atualizarFirmware()` `public` ou `protected` acionado pela `Oficina`**: descartado por expor o comportamento a chamadas diretas externas, contrariando a especificação.

## Consequências
+ Separação clara de responsabilidades (SRP): `Oficina` gerencia o ciclo de turnos e o estoque; `Androide` garante encapsulamento estrito da progressão e do firmware.
+ A visibilidade `private` assegura em tempo de compilação que nenhuma outra classe nem a interface de usuário chamem `atualizarFirmware()`.
- O avanço do tempo depende de as atividades serem invocadas pelos métodos fachada de `Oficina`, e não diretamente nas instâncias de `Androide`.

## Classes e pacotes afetados
`br.ufjf.dcc.oficina.Oficina`, `br.ufjf.dcc.oficina.Frota`, `br.ufjf.dcc.androide.Androide`
