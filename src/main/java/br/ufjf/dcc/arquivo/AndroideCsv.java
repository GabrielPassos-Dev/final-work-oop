package br.ufjf.dcc.arquivo;

import br.ufjf.dcc.androide.Androide;
import br.ufjf.dcc.androide.Modelo;
import br.ufjf.dcc.oficina.Frota;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Conversor responsável pela importação e exportação de androides em CSV.
 *
 * @author Lucas Nascimento (202535012)
 */
public class AndroideCsv {

    public static final Path ARQUIVO_INICIAL = Path.of("dados", "androides.csv");
    public static final String[] CABECALHO = {
            "modelo", "nome", "idade", "nivel", "experiencia", "bateria", "lubrificacao", "estabilidade"
    };
    public static final String PREFIXO_EXPORTAR = "androides";
    private static final int QUANTIDADE_COLUNAS = 8;

    public static ArrayList<Androide> importar() {
        return importar(ARQUIVO_INICIAL);
    }

    public static ArrayList<Androide> importar(Path caminho) {
        List<String[]> linhas = LeitorCsv.ler(caminho, QUANTIDADE_COLUNAS);
        ArrayList<Androide> androides = new ArrayList<>();

        for (String[] colunas : linhas) {
            try {
                androides.add(converter(colunas));
            } catch (IllegalArgumentException e) {
                System.out.println("Linha ignorada (" + String.join(";", colunas) + "): " + e.getMessage());
            }
        }

        return androides;
    }

    public static Path exportar(Frota frota) {
        List<String[]> linhas = new ArrayList<>();
        for (Androide androide : frota.listar()) {
            linhas.add(paraColunas(androide));
        }
        return EscritorCsv.escrever(PREFIXO_EXPORTAR, CABECALHO, linhas);
    }

    private static Androide converter(String[] colunas) {
        Modelo modelo = lerModelo(colunas[0]);

        return Androide.criar(
                modelo,
                colunas[1],
                lerInteiro(colunas[2], "idade"),
                lerInteiro(colunas[3], "nivel"),
                lerInteiro(colunas[4], "experiencia"),
                lerInteiro(colunas[5], "bateria"),
                lerInteiro(colunas[6], "lubrificacao"),
                lerInteiro(colunas[7], "estabilidade")
        );
    }

    private static Modelo lerModelo(String texto) {
        try {
            return Modelo.valueOf(texto);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("modelo desconhecido '" + texto + "'");
        }
    }

    private static int lerInteiro(String texto, String campo) {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("o campo " + campo + " não é um número: '" + texto + "'");
        }
    }

    private static String[] paraColunas(Androide a) {
        return new String[]{
                a.getModelo().name(),
                a.getNome(),
                String.valueOf(a.getIdade()),
                String.valueOf(a.getNivel()),
                String.valueOf(a.getExperiencia()),
                String.valueOf(a.getBateria()),
                String.valueOf(a.getLubrificacao()),
                String.valueOf(a.getEstabilidade())
        };
    }
}