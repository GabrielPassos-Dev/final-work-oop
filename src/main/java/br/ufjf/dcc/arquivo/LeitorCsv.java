package br.ufjf.dcc.arquivo;

import br.ufjf.dcc.exceptions.ArquivoInvalidoException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Leitor e validador genérico de arquivos CSV em UTF-8 separados por ponto e vírgula.
 *
 * @author Lucas Nascimento (202535012)
 * @author Daniel Behrensdorf (202535003)
 */
public class LeitorCsv {

    public static final String SEPARADOR = ";";

    /**
     * Converte o texto digitado em Path e valida se aponta para um arquivo legível.
     */
    public static Path validarArquivo(String texto) {
        String limpo = texto.strip();
        boolean entreAspas = limpo.length() >= 2
                && ((limpo.startsWith("\"") && limpo.endsWith("\""))
                || (limpo.startsWith("'") && limpo.endsWith("'")));
        if (entreAspas) {
            limpo = limpo.substring(1, limpo.length() - 1).strip();
        }

        if (limpo.isEmpty()) {
            throw new ArquivoInvalidoException("O caminho do arquivo não pode ser vazio.");
        }

        Path caminho;
        try {
            caminho = Path.of(limpo);
        } catch (InvalidPathException e) {
            throw new ArquivoInvalidoException("Caminho inválido: " + limpo);
        }
        return validarArquivo(caminho);
    }


    public static Path validarArquivo(Path caminho) {
        if (!Files.exists(caminho)) {
            throw new ArquivoInvalidoException("Arquivo não encontrado: " + caminho.toAbsolutePath());
        }
        if (Files.isDirectory(caminho)) {
            throw new ArquivoInvalidoException("O caminho aponta para uma pasta, não para um arquivo: "
                    + caminho.toAbsolutePath());
        }
        if (!Files.isReadable(caminho)) {
            throw new ArquivoInvalidoException("Sem permissão para ler o arquivo: " + caminho.toAbsolutePath());
        }
        return caminho;
    }

    public static List<String[]> ler(Path caminho, int quantidadeColunas) {
        List<String[]> linhas = new ArrayList<>();

        if (!Files.exists(caminho)) {
            System.out.println("Arquivo não encontrado: " + caminho);
            return linhas;
        }

        try {
            List<String> todasAsLinhas = Files.readAllLines(caminho, StandardCharsets.UTF_8);

            if (todasAsLinhas.isEmpty()) {
                System.out.println("Arquivo vazio: " + caminho);
                return linhas;
            }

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