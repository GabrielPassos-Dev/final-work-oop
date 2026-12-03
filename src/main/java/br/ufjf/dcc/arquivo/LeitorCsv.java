package br.ufjf.dcc.arquivo;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class LeitorCsv {

    public static final String SEPARADOR = ";";
    public static final Charset CHARSET = StandardCharsets.UTF_8;
    private static final String BOM_UTF8 = "\uFEFF";

    @FunctionalInterface
    public interface ConversorLinha<T> {
        T converter(String[] colunas);
    }

    public record ResultadoLeitura<T>(
            List<T> registros,
            List<String> avisos,
            boolean sucesso
    ) {
        public ResultadoLeitura {
            registros = List.copyOf(registros);
            avisos = List.copyOf(avisos);
        }
    }

    private LeitorCsv() {
    }

    public static <T> List<T> ler(
            String caminho,
            String[] cabecalhoEsperado,
            ConversorLinha<T> conversor
    ) {
        if (caminho == null || caminho.isBlank()) {
            System.out.println("Caminho do arquivo CSV não informado.");
            return List.of();
        }
        return ler(Path.of(caminho), cabecalhoEsperado, conversor);
    }

    public static <T> List<T> ler(
            Path caminho,
            String[] cabecalhoEsperado,
            ConversorLinha<T> conversor
    ) {
        Objects.requireNonNull(cabecalhoEsperado, "Cabeçalho esperado não pode ser nulo.");
        return lerComRelatorio(caminho, cabecalhoEsperado.length, cabecalhoEsperado, conversor, System.out::println)
                .registros();
    }

    public static <T> ResultadoLeitura<T> lerComRelatorio(
            Path caminho,
            String[] cabecalhoEsperado,
            ConversorLinha<T> conversor
    ) {
        Objects.requireNonNull(cabecalhoEsperado, "Cabeçalho esperado não pode ser nulo.");
        return lerComRelatorio(caminho, cabecalhoEsperado.length, cabecalhoEsperado, conversor, System.out::println);
    }

    public static <T> ResultadoLeitura<T> lerComRelatorio(
            Path caminho,
            int quantidadeColunas,
            String[] cabecalhoEsperado,
            ConversorLinha<T> conversor,
            Consumer<String> notificador
    ) {
        Objects.requireNonNull(conversor, "Conversor de linha não pode ser nulo.");
        if (quantidadeColunas <= 0) {
            throw new IllegalArgumentException("Quantidade de colunas deve ser positiva.");
        }

        List<T> registros = new ArrayList<>();
        List<String> avisos = new ArrayList<>();

        if (caminho == null) {
            registrarAviso(avisos, notificador, "Caminho do arquivo CSV não informado.");
            return new ResultadoLeitura<>(registros, avisos, false);
        }

        if (!Files.exists(caminho)) {
            registrarAviso(avisos, notificador, "Arquivo CSV não encontrado: " + caminho);
            return new ResultadoLeitura<>(registros, avisos, false);
        }

        if (Files.isDirectory(caminho)) {
            registrarAviso(avisos, notificador, "O caminho informado é um diretório, não um arquivo CSV: " + caminho);
            return new ResultadoLeitura<>(registros, avisos, false);
        }

        if (!Files.isReadable(caminho)) {
            registrarAviso(avisos, notificador, "Arquivo CSV sem permissão de leitura: " + caminho);
            return new ResultadoLeitura<>(registros, avisos, false);
        }

        try (BufferedReader leitor = Files.newBufferedReader(caminho, CHARSET)) {
            String primeiraLinha = leitor.readLine();
            if (primeiraLinha == null) {
                registrarAviso(avisos, notificador, "Arquivo CSV vazio: " + caminho);
                return new ResultadoLeitura<>(registros, avisos, false);
            }

            if (primeiraLinha.startsWith(BOM_UTF8)) {
                primeiraLinha = primeiraLinha.substring(1);
            }

            validarCabecalho(primeiraLinha, cabecalhoEsperado, avisos, notificador);

            String linha;
            int numeroLinha = 1;
            while ((linha = leitor.readLine()) != null) {
                numeroLinha++;
                if (linha.isBlank()) {
                    registrarAviso(avisos, notificador,
                            "Linha " + numeroLinha + " ignorada: linha em branco.");
                    continue;
                }

                String[] colunas = linha.split(SEPARADOR, -1);
                if (colunas.length != quantidadeColunas) {
                    registrarAviso(avisos, notificador, String.format(
                            "Linha %d ignorada: quantidade de colunas inválida (esperado %d, encontrado %d).",
                            numeroLinha, quantidadeColunas, colunas.length));
                    continue;
                }

                for (int i = 0; i < colunas.length; i++) {
                    colunas[i] = colunas[i].strip();
                }

                try {
                    T registro = conversor.converter(colunas);
                    if (registro != null) {
                        registros.add(registro);
                    }
                } catch (IllegalArgumentException e) {
                    registrarAviso(avisos, notificador,
                            "Linha " + numeroLinha + " ignorada: " + e.getMessage());
                } catch (Exception e) {
                    registrarAviso(avisos, notificador,
                            "Linha " + numeroLinha + " ignorada: erro ao processar dados (" + e.getMessage() + ").");
                }
            }

            return new ResultadoLeitura<>(registros, avisos, true);
        } catch (IOException e) {
            registrarAviso(avisos, notificador,
                    "Erro ao ler arquivo CSV '" + caminho + "': " + e.getMessage());
            return new ResultadoLeitura<>(registros, avisos, false);
        }
    }

    private static void validarCabecalho(
            String primeiraLinha,
            String[] cabecalhoEsperado,
            List<String> avisos,
            Consumer<String> notificador
    ) {
        if (primeiraLinha.isBlank()) {
            registrarAviso(avisos, notificador, "Linha 1 ignorada: cabeçalho em branco.");
            return;
        }

        if (cabecalhoEsperado == null) {
            return;
        }

        String[] colunasCabecalho = primeiraLinha.split(SEPARADOR, -1);
        boolean valido = colunasCabecalho.length == cabecalhoEsperado.length;
        if (valido) {
            for (int i = 0; i < cabecalhoEsperado.length; i++) {
                if (!colunasCabecalho[i].strip().equalsIgnoreCase(cabecalhoEsperado[i])) {
                    valido = false;
                    break;
                }
            }
        }

        if (!valido) {
            registrarAviso(avisos, notificador, String.format(
                    "Aviso na linha 1 (cabeçalho): esperado '%s', encontrado '%s'.",
                    String.join(SEPARADOR, cabecalhoEsperado), primeiraLinha));
        }
    }

    private static void registrarAviso(
            List<String> avisos,
            Consumer<String> notificador,
            String mensagem
    ) {
        avisos.add(mensagem);
        if (notificador != null) {
            notificador.accept(mensagem);
        }
    }
}
