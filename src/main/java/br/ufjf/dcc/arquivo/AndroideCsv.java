package br.ufjf.dcc.arquivo;

import br.ufjf.dcc.androide.Androide;
import br.ufjf.dcc.androide.Modelo;
import br.ufjf.dcc.oficina.Frota;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class AndroideCsv {

    public static final Path ARQUIVO_INICIAL = Path.of("dados", "androides.csv");
    public static final String[] CABECALHO = {
            "modelo", "nome", "idade", "nivel", "experiencia", "bateria", "lubrificacao", "estabilidade"
    };
    private static final int QUANTIDADE_COLUNAS = 8;

    private AndroideCsv() {}

    public static void carregarIniciais(Frota frota) {
        importar(ARQUIVO_INICIAL, frota);
    }

    public static void importar(Path caminho, Frota frota) {
        List<String[]> linhas = LeitorCsv.ler(caminho, QUANTIDADE_COLUNAS);
        int importados = 0;

        for (String[] colunas : linhas) {
            try {
                Androide androide = converter(colunas);
                if (frota.adicionar(androide)) {
                    importados++;
                } else {
                    System.out.println("Androide repetido, ignorado: " + colunas[1]);
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Linha ignorada (" + String.join(";", colunas) + "): " + e.getMessage());
            }
        }

        System.out.println(importados + " androide(s) importado(s).");
    }

    public static Path exportar(Frota frota) {
        List<String[]> linhas = new ArrayList<>();
        for (Androide androide : frota.listar()) {
            linhas.add(paraColunas(androide));
        }
        return EscritorCsv.escrever("androides", CABECALHO, linhas);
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