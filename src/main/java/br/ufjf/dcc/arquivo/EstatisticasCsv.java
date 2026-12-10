package br.ufjf.dcc.arquivo;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Exporta os indicadores estatísticos da oficina para arquivo CSV.
 *
 * @author Lucas Nascimento (202535012)
 */
public class EstatisticasCsv {

    private static final String[] CABECALHO = {"indicador", "valor"};

    public static Path exportar(Map<String, String> indicadores) {
        List<String[]> linhas = new ArrayList<>();
        for (Map.Entry<String, String> indicador : indicadores.entrySet()) {
            linhas.add(new String[]{indicador.getKey(), indicador.getValue()});
        }
        return EscritorCsv.escrever("estatisticas", CABECALHO, linhas);
    }
}