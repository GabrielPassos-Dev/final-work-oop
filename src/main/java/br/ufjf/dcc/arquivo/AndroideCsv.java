package br.ufjf.dcc.arquivo;

import br.ufjf.dcc.androide.Androide;
import br.ufjf.dcc.androide.Modelo;
import br.ufjf.dcc.oficina.Frota;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

public class AndroideCsv {

    public static final Path CAMINHO_PADRAO = Path.of("dados", "androides.csv");
    public static final String PREFIXO_SAIDA = "androides";
    public static final String[] CABECALHO = {
            "modelo", "nome", "idade", "nivel", "experiencia", "bateria", "lubrificacao", "estabilidade"
    };

    public record ResultadoImportacao(
            int importados,
            int duplicadosIgnorados,
            int linhasInvalidas,
            boolean sucesso,
            List<String> mensagens
    ) {
        public ResultadoImportacao {
            mensagens = List.copyOf(mensagens);
        }
    }

    private AndroideCsv() {
    }

    public static List<Androide> carregarIniciais() {
        return ler(CAMINHO_PADRAO);
    }

    public static ResultadoImportacao carregarIniciais(Frota frota) {
        return importar(CAMINHO_PADRAO, frota);
    }

    public static List<Androide> ler(String caminho) {
        if (caminho == null || caminho.isBlank()) {
            System.out.println("Caminho do arquivo de androides não informado.");
            return List.of();
        }
        return ler(Path.of(caminho));
    }

    public static List<Androide> ler(Path caminho) {
        LeitorCsv.ResultadoLeitura<Androide> resultado = LeitorCsv.lerComRelatorio(
                caminho, CABECALHO.length, CABECALHO, AndroideCsv::converterLinha, System.out::println);

        Set<Androide> semDuplicados = new LinkedHashSet<>();
        for (Androide androide : resultado.registros()) {
            if (!semDuplicados.add(androide)) {
                System.out.println("Androide duplicado ignorado no CSV: "
                        + androide.getNome() + " (" + androide.getModelo() + ").");
            }
        }
        return new ArrayList<>(semDuplicados);
    }

    public static ResultadoImportacao importar(String caminho, Frota frota) {
        if (caminho == null || caminho.isBlank()) {
            String msg = "Caminho do arquivo de importação não informado.";
            System.out.println(msg);
            return new ResultadoImportacao(0, 0, 0, false, List.of(msg));
        }
        return importar(Path.of(caminho), frota, System.out::println);
    }

    public static ResultadoImportacao importar(Path caminho, Frota frota) {
        return importar(caminho, frota, System.out::println);
    }

    public static ResultadoImportacao importar(
            Path caminho,
            Frota frota,
            Consumer<String> notificador
    ) {
        Objects.requireNonNull(frota, "Frota não pode ser nula.");

        LeitorCsv.ResultadoLeitura<Androide> leitura = LeitorCsv.lerComRelatorio(
                caminho, CABECALHO.length, CABECALHO, AndroideCsv::converterLinha, notificador);

        List<String> mensagens = new ArrayList<>(leitura.avisos());
        int linhasInvalidas = 0;
        for (String aviso : leitura.avisos()) {
            if (aviso.startsWith("Linha ")) {
                linhasInvalidas++;
            }
        }

        int importados = 0;
        int duplicados = 0;
        for (Androide androide : leitura.registros()) {
            if (frota.adicionar(androide)) {
                importados++;
            } else {
                duplicados++;
                String msg = "Androide duplicado ignorado: "
                        + androide.getNome() + " (" + androide.getModelo() + ").";
                mensagens.add(msg);
                if (notificador != null) {
                    notificador.accept(msg);
                }
            }
        }

        return new ResultadoImportacao(
                importados,
                duplicados,
                linhasInvalidas,
                leitura.sucesso(),
                mensagens
        );
    }

    public static Optional<Path> exportar(Frota frota) {
        Objects.requireNonNull(frota, "Frota não pode ser nula.");
        return exportar(frota.listar());
    }

    public static Optional<Path> exportar(List<Androide> androides) {
        return exportar(EscritorCsv.DIRETORIO_SAIDA, androides);
    }

    public static Optional<Path> exportar(Path diretorioSaida, List<Androide> androides) {
        Objects.requireNonNull(androides, "Lista de androides não pode ser nula.");
        return EscritorCsv.escrever(
                diretorioSaida,
                PREFIXO_SAIDA,
                CABECALHO,
                androides,
                AndroideCsv::converterParaColunas
        );
    }

    private static Androide converterLinha(String[] colunas) {
        Modelo modelo = parseModelo(colunas[0]);
        String nome = colunas[1];
        int idade = parseInteiro(colunas[2], "idade");
        int nivel = parseInteiro(colunas[3], "nivel");
        int experiencia = parseInteiro(colunas[4], "experiencia");
        int bateria = parseInteiro(colunas[5], "bateria");
        int lubrificacao = parseInteiro(colunas[6], "lubrificacao");
        int estabilidade = parseInteiro(colunas[7], "estabilidade");

        return Androide.criar(
                modelo, nome, idade, nivel, experiencia, bateria, lubrificacao, estabilidade
        );
    }

    private static String[] converterParaColunas(Androide androide) {
        return new String[]{
                androide.getModelo().name(),
                androide.getNome(),
                String.valueOf(androide.getIdade()),
                String.valueOf(androide.getNivel()),
                String.valueOf(androide.getExperiencia()),
                String.valueOf(androide.getBateria()),
                String.valueOf(androide.getLubrificacao()),
                String.valueOf(androide.getEstabilidade())
        };
    }

    private static Modelo parseModelo(String valor) {
        if (valor == null || valor.isEmpty()) {
            throw new IllegalArgumentException("modelo vazio.");
        }
        try {
            return Modelo.valueOf(valor);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("modelo desconhecido: '" + valor + "'.");
        }
    }

    private static int parseInteiro(String valor, String campo) {
        if (valor == null || valor.isEmpty()) {
            throw new IllegalArgumentException("campo '" + campo + "' vazio.");
        }
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "número mal formatado no campo '" + campo + "': '" + valor + "'.");
        }
    }
}
