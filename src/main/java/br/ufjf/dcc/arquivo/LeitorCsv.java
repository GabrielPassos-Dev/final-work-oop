package br.ufjf.dcc.arquivo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class LeitorCsv {

    public static final String SEPARADOR = ";";

    private LeitorCsv() {}

    public static List<String[]> ler(Path caminho, int quantidadeColunas) {
        List<String[]> linhas = new ArrayList<>();

        if (!Files.exists(caminho)) {
            System.out.println("Arquivo não encontrado: " + caminho);
            return linhas;
        }

        try {
            List<String> todasAsLinhas = Files.readAllLines(caminho, StandardCharsets.UTF_8);

            for (int i = 1; i < todasAsLinhas.size(); i++) {
                String linha = todasAsLinhas.get(i);
                int numeroDaLinha = i + 1;

                if (linha.isBlank()) {
                    continue;
                }

                String[] colunas = linha.split(SEPARADOR, -1);
                if (colunas.length != quantidadeColunas) {
                    System.out.println("Linha " + numeroDaLinha + " ignorada: esperava "
                            + quantidadeColunas + " colunas e encontrou " + colunas.length + ".");
                    continue;
                }

                for (int j = 0; j < colunas.length; j++) {
                    colunas[j] = colunas[j].trim();
                }
                linhas.add(colunas);
            }
        } catch (IOException e) {
            System.out.println("Erro ao ler o arquivo " + caminho + ": " + e.getMessage());
        }

        return linhas;
    }
}