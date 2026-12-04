package br.ufjf.dcc.arquivo;

import br.ufjf.dcc.almoxarifado.Insumo;

import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class EstoqueCsv {

    public static final Path ARQUIVO_INICIAL = Path.of("dados", "estoque.csv");
    private static final int QUANTIDADE_COLUNAS = 2;

    private EstoqueCsv() {}

    public static Map<Insumo, Integer> carregar(Path caminho) {
        Map<Insumo, Integer> estoque = new EnumMap<>(Insumo.class);
        for (Insumo insumo : Insumo.values()) {
            estoque.put(insumo, 0);
        }

        List<String[]> linhas = LeitorCsv.ler(caminho, QUANTIDADE_COLUNAS);
        for (String[] colunas : linhas) {
            try {
                Insumo insumo = lerInsumo(colunas[0]);
                int quantidade = Integer.parseInt(colunas[1]);
                if (quantidade < 0) {
                    throw new IllegalArgumentException("quantidade não pode ser negativa");
                }
                estoque.put(insumo, quantidade);
            } catch (IllegalArgumentException e) {
                System.out.println("Linha ignorada (" + String.join(";", colunas) + "): " + e.getMessage());
            }
        }

        return estoque;
    }

    private static Insumo lerInsumo(String texto) {
        String nomeNoEnum = texto.equals("OLEO_SINTETICO") ? "OLEO_SINTETICO_LEVE" : texto;
        try {
            return Insumo.valueOf(nomeNoEnum);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("insumo desconhecido '" + texto + "'");
        }
    }
}