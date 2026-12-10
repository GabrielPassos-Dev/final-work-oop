package br.ufjf.dcc.arquivo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Utilitário genérico de escrita de arquivos CSV sem sobrescrita na pasta de saída.
 *
 * @author Lucas Nascimento (202535012)
 */
public class EscritorCsv {

    public static final String SEPARADOR = ";";
    public static final Path PASTA_SAIDA = Path.of("saida");
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    public static Path escrever(String prefixo, String[] cabecalho, List<String[]> linhas) {
        try {
            Files.createDirectories(PASTA_SAIDA);
            Path arquivo = gerarNomeNovo(prefixo);

            List<String> textoDoArquivo = new ArrayList<>();
            textoDoArquivo.add(String.join(SEPARADOR, cabecalho));
            for (String[] linha : linhas) {
                textoDoArquivo.add(String.join(SEPARADOR, linha));
            }

            Files.write(arquivo, textoDoArquivo, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
            return arquivo;
        } catch (IOException e) {
            System.out.println("Erro ao gravar o arquivo: " + e.getMessage());
            return null;
        }
    }

    private static Path gerarNomeNovo(String prefixo) {
        String dataHora = LocalDateTime.now().format(FORMATO_DATA);
        Path arquivo = PASTA_SAIDA.resolve(prefixo + "_" + dataHora + ".csv");

        int sufixo = 2;
        while (Files.exists(arquivo)) {
            arquivo = PASTA_SAIDA.resolve(prefixo + "_" + dataHora + "_" + sufixo + ".csv");
            sufixo++;
        }
        return arquivo;
    }
}