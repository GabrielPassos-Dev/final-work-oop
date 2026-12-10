# ADR 0004 – Leitura e escrita de arquivos CSV sem bibliotecas externas

Status: Aceita
Data: 2026-12-06
Autor principal: Lucas Nascimento (202535012)
Revisor: Gabriel Passos (202535024)

## Contexto
O sistema deve ler os arquivos iniciais `dados/androides.csv` e `dados/estoque.csv` sem modificá-los, além de importar e exportar androides e estatísticas em CSV (separador `;`, UTF-8, primeira linha cabeçalho) usando apenas a biblioteca padrão do Java. Linhas inválidas devem ser ignoradas com aviso ao usuário, e as exportações em `saida/` nunca podem sobrescrever arquivos existentes.

## Decisão
O pacote `br.ufjf.dcc.arquivo` foi dividido entre utilitários genéricos de I/O e conversores de domínio:
- **`LeitorCsv` (leitor genérico reutilizável)**: lê o arquivo via `Files.readAllLines` em `UTF-8`, pula o cabeçalho, ignora linhas em branco, divide com `split(";", -1)` e verifica a quantidade esperada de colunas, retornando `List<String[]>`. Linhas com número incorreto de colunas ou falha de arquivo geram mensagem informativa sem interromper o programa.
- **`EscritorCsv` (escritor genérico reutilizável)**: garante a criação da pasta `saida/` com `Files.createDirectories`, gera nomes `<prefixo>_yyyyMMdd_HHmmss.csv` via `LocalDateTime`, adiciona sufixos `_2`, `_3`, ... em caso de colisão no mesmo segundo e grava com `StandardOpenOption.CREATE_NEW` em `UTF-8`.
- **`AndroideCsv`, `EstoqueCsv` e `EstatisticasCsv`**: utilizam `LeitorCsv` e `EscritorCsv` para mapear colunas para `Androide`, `Frota`, `Insumo` e `Map<String, String>`. Em `AndroideCsv` e `EstoqueCsv`, cada linha é convertida em bloco `try/catch (IllegalArgumentException)`, ignorando registros com modelo/insumo desconhecido, número mal formatado ou valor fora dos limites (0–99 / idade negativa), informando a linha e o motivo e prosseguindo normalmente.

## Alternativas consideradas
- **Implementar leitura/escrita separada em cada classe de domínio**: descartada por duplicar manipulação de `Path`, `Files`, codificação UTF-8 e prevenção de colisão de nomes.
- **Leitor genérico parametrizado com `Function<String[], T>`**: descartado para manter `LeitorCsv` simples e sem lambdas obrigatórias de tratamento de erro, delegando a validação semântica a cada conversor.

## Consequências
+ Foi possível criar leitor (`LeitorCsv`) e escritor (`EscritorCsv`) genéricos para todas as operações CSV do sistema, respeitando o SRP e sem dependências externas.
+ `StandardOpenOption.CREATE_NEW` com verificação de sufixo garante que nenhum arquivo existente seja sobrescrito.
- Como `LeitorCsv` retorna apenas `List<String[]>` sem metadado do índice original da linha, erros de parsing/faixa em `AndroideCsv` e `EstoqueCsv` exibem o conteúdo da linha ignorada em vez do número da linha no arquivo.

## Classes e pacotes afetados
`br.ufjf.dcc.arquivo.LeitorCsv`, `br.ufjf.dcc.arquivo.EscritorCsv`, `br.ufjf.dcc.arquivo.AndroideCsv`, `br.ufjf.dcc.arquivo.EstoqueCsv`, `br.ufjf.dcc.arquivo.EstatisticasCsv`
