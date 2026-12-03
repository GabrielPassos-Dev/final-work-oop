package br.ufjf.dcc.arquivo;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

public class EscritorCsv {

    public static final String SEPARADOR = ";";
    public static final Charset CHARSET = StandardCharsets.UTF_8;
    public static final Path DIRETORIO_SAIDA = Path.of("saida");
    public static final Path DIRETORIO_DADOS = Path.of("dados");

    private static final DateTimeFormatter FORMATO_DATA_HORA =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    @FunctionalInterface
    public interface ConversorEscrita<T> {
        String[] converter(T registro);
    }

    private EscritorCsv() {
    }

    public static <T> Optional<Path> escrever(
            String prefixo,
            String[] cabecalho,
            Iterable<T> registros,
            ConversorEscrita<T> conversor
    ) {
        return escrever(DIRETORIO_SAIDA, prefixo, cabecalho, registros, conversor,
                LocalDateTime.now(), System.out::println);
    }

    public static <T> Optional<Path> escrever(
            Path diretorioSaida,
            String prefixo,
            String[] cabecalho,
            Iterable<T> registros,
            ConversorEscrita<T> conversor
    ) {
        return escrever(diretorioSaida, prefixo, cabecalho, registros, conversor,
                LocalDateTime.now(), System.out::println);
    }

    public static Optional<Path> escreverLinhas(
            String prefixo,
            String[] cabecalho,
            Iterable<String[]> linhas
    ) {
        return escrever(DIRETORIO_SAIDA, prefixo, cabecalho, linhas, linha -> linha,
                LocalDateTime.now(), System.out::println);
    }

    public static <T> Optional<Path> escrever(
            Path diretorioSaida,
            String prefixo,
            String[] cabecalho,
            Iterable<T> registros,
            ConversorEscrita<T> conversor,
            LocalDateTime dataHora,
            Consumer<String> notificador
    ) {
        try {
            Objects.requireNonNull(cabecalho, "Cabeçalho não pode ser nulo.");
            Objects.requireNonNull(registros, "Lista de registros não pode ser nula.");
            Objects.requireNonNull(conversor, "Conversor de escrita não pode ser nulo.");
            Objects.requireNonNull(dataHora, "Data e hora não podem ser nulas.");

            validarDiretorioSeguro(diretorioSaida);
            Files.createDirectories(diretorioSaida);

            while (true) {
                Path caminho = gerarCaminhoUnico(diretorioSaida, prefixo, dataHora);
                try (BufferedWriter escritor = Files.newBufferedWriter(
                        caminho, CHARSET, StandardOpenOption.CREATE_NEW)) {
                    escritor.write(String.join(SEPARADOR, cabecalho));
                    escritor.newLine();

                    for (T registro : registros) {
                        if (registro == null) {
                            continue;
                        }
                        String[] colunas = conversor.converter(registro);
                        if (colunas == null || colunas.length != cabecalho.length) {
                            throw new IllegalArgumentException(String.format(
                                    "Quantidade de colunas inválida na escrita (esperado %d, encontrado %d).",
                                    cabecalho.length, colunas == null ? 0 : colunas.length));
                        }
                        escritor.write(String.join(SEPARADOR, colunas));
                        escritor.newLine();
                    }

                    return Optional.of(caminho);
                } catch (FileAlreadyExistsException ignored) {
                    // Outro arquivo foi criado exatamente no mesmo instante; tenta o próximo sufixo.
                }
            }
        } catch (IOException | IllegalArgumentException e) {
            if (notificador != null) {
                notificador.accept("Erro ao escrever arquivo CSV: " + e.getMessage());
            }
            return Optional.empty();
        }
    }

    public static Path gerarCaminhoSaida(String prefixo) throws IOException {
        return gerarCaminhoSaida(DIRETORIO_SAIDA, prefixo, LocalDateTime.now());
    }

    public static Path gerarCaminhoSaida(
            Path diretorioSaida,
            String prefixo,
            LocalDateTime dataHora
    ) throws IOException {
        validarDiretorioSeguro(diretorioSaida);
        Files.createDirectories(diretorioSaida);
        return gerarCaminhoUnico(diretorioSaida, prefixo, dataHora);
    }

    private static Path gerarCaminhoUnico(
            Path diretorioSaida,
            String prefixo,
            LocalDateTime dataHora
    ) {
        if (prefixo == null || prefixo.isBlank()) {
            throw new IllegalArgumentException("Prefixo do arquivo CSV não pode ser vazio.");
        }
        String timestamp = dataHora.format(FORMATO_DATA_HORA);
        String nomeBase = prefixo.strip() + "_" + timestamp;

        Path candidato = diretorioSaida.resolve(nomeBase + ".csv");
        int sufixo = 2;
        while (Files.exists(candidato)) {
            candidato = diretorioSaida.resolve(nomeBase + "_" + sufixo + ".csv");
            sufixo++;
        }
        return candidato;
    }

    private static void validarDiretorioSeguro(Path diretorioSaida) {
        if (diretorioSaida == null) {
            throw new IllegalArgumentException("Diretório de saída não pode ser nulo.");
        }
        Path saidaNormalizada = diretorioSaida.toAbsolutePath().normalize();
        Path dadosNormalizado = DIRETORIO_DADOS.toAbsolutePath().normalize();
        if (saidaNormalizada.startsWith(dadosNormalizado)) {
            throw new IllegalArgumentException(
                    "Não é permitido escrever arquivos na pasta de entrada dados/.");
        }
    }
}
