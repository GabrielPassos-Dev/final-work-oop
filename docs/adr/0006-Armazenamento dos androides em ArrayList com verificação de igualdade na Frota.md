# ADR 0006 - Armazenamento dos androides em ArrayList com verificação de igualdade na Frota

Status: Aceita
Data: 2026-12-09
Autor principal: Daniel Behrensdorf (202535003)
Revisor: Gabriel Passos (202535024)

## Contexto

A `Frota` precisa armazenar, em tempo de execução, os androides instanciados pela oficina. Há uma regra obrigatória: não podem existir androides iguais na frota, seja ao importar androides de arquivo, seja ao exportá-los, seja ao adicionar um androide novo pela interface.

Os atributos de um androide (como experiência, nível, bateria, lubrificação e estado) mudam durante a execução, conforme ele treina, mapeia, diagnostica, compete e recarrega. Portanto, dois androides distintos podem passar a ter os mesmos valores em algum momento, e a escolha da estrutura de dados precisa lidar com isso de forma previsível.

## Decisão

- Armazenar os androides em um `ArrayList<Androide>` dentro de `Frota`.
- A própria `Frota` verifica, na importação (`adicionarTodos`) e na adição de novos androides (`adicionar`), se já existe um androide igual na lista antes de inserir. Se existir, o androide não é inserido.
- Sobrescrever `equals` e `hashCode` em `Androide`, definindo a igualdade pelos atributos do androide, de modo que a verificação da `Frota` use um critério único e centralizado.

## Alternativas consideradas

- **Usar um `Set` (`HashSet`) para armazenar os androides:** eliminaria a necessidade de a `Frota` verificar a igualdade diretamente, pois o próprio `Set` rejeitaria duplicatas. Foi descartado porque os atributos usados em `equals` e `hashCode` não são todos `final`. Dois androides distintos podem ficar com atributos iguais durante a execução, e um androide já inserido pode mudar de `hashCode` depois de entrar no conjunto. Isso quebra o contrato do `Set` (buscas e remoções falham, duplicatas passam despercebidas) e gera comportamento imprevisível.

## Consequências

- **Positivas:**
  - Comportamento previsível: a verificação ocorre no momento da inserção, com os valores atuais dos atributos, sem depender de um índice de hash que pode ficar desatualizado.
  - A ordem de inserção é mantida e o acesso por índice é direto, o que ajuda a seleção por índice na interface e a exportação ordenada.
  - A regra de unicidade fica concentrada em `Frota` e `Androide`, com ponto único de manutenção.
- **Negativas:**
  - A verificação de duplicidade é linear, O(n) por inserção, e a importação em lote custa O(n·m). É aceitável para o tamanho esperado da frota, mas não escala bem para volumes muito grandes.
  - A unicidade só é garantida no momento da inserção. Se os atributos de dois androides já presentes se tornarem iguais depois, a `Frota` não os remove automaticamente.
  - Qualquer novo caminho de inserção deve passar pela verificação da `Frota`. Inserir direto na lista contornaria a regra, por isso a lista não é exposta para modificação externa.
  - `equals` e `hashCode` devem permanecer consistentes entre si e cobrir os atributos definidos. Mudanças nesses atributos exigem revisar os dois métodos.

## Classes e pacotes afetados

- `androide.Androide` (sobrescrita de `equals` e `hashCode`)
- `oficina.Frota` (`ArrayList`, `adicionar` e `adicionarTodos` com verificação de duplicidade)
