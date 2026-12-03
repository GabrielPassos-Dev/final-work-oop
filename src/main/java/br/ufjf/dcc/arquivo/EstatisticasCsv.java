package br.ufjf.dcc.arquivo;

import br.ufjf.dcc.almoxarifado.Almoxarifado;
import br.ufjf.dcc.almoxarifado.Insumo;
import br.ufjf.dcc.androide.Androide;
import br.ufjf.dcc.androide.Modelo;
import br.ufjf.dcc.oficina.Frota;

import java.nio.file.Path;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class EstatisticasCsv {

    public static final String PREFIXO_SAIDA = "estatisticas";
    public static final String[] CABECALHO = {"indicador", "valor"};

    private EstatisticasCsv() {}

    public static Optional<Path> exportar(Map<String, ?> indicadores) {
        return exportar(EscritorCsv.DIRETORIO_SAIDA, indicadores);
    }

    public static Optional<Path> exportar(Path diretorioSaida, Map<String, ?> indicadores) {
        Objects.requireNonNull(indicadores, "Mapa de indicadores não pode ser nulo.");
        return EscritorCsv.escrever(
                diretorioSaida,
                PREFIXO_SAIDA,
                CABECALHO,
                indicadores.entrySet(),
                entry -> new String[]{
                        String.valueOf(entry.getKey()),
                        String.valueOf(entry.getValue())
                }
        );
    }

    public static Optional<Path> exportar(
            Frota frota,
            int turnoAtual,
            int unidadesTempoNoTurno
    ) {
        return exportar(frota, turnoAtual, unidadesTempoNoTurno, lerEstoqueAlmoxarifado());
    }

    public static Optional<Path> exportar(
            Frota frota,
            int turnoAtual,
            int unidadesTempoNoTurno,
            Map<Insumo, Integer> estoque
    ) {
        return exportar(EscritorCsv.DIRETORIO_SAIDA, frota, turnoAtual, unidadesTempoNoTurno, estoque);
    }

    public static Optional<Path> exportar(
            Path diretorioSaida,
            Frota frota,
            int turnoAtual,
            int unidadesTempoNoTurno,
            Map<Insumo, Integer> estoque
    ) {
        Map<String, String> indicadores =
                montarIndicadores(frota, turnoAtual, unidadesTempoNoTurno, estoque);
        return exportar(diretorioSaida, indicadores);
    }

    public static Map<String, String> montarIndicadores(
            Frota frota,
            int turnoAtual,
            int unidadesTempoNoTurno,
            Map<Insumo, Integer> estoque
    ) {
        Objects.requireNonNull(frota, "Frota não pode ser nula.");
        Objects.requireNonNull(estoque, "Mapa de estoque não pode ser nulo.");

        Map<String, String> indicadores = new LinkedHashMap<>();

        long totalAtivos = frota.contarAtivos();
        long totalDesativados = frota.tamanho() - totalAtivos;

        indicadores.put("total_androides_criados", String.valueOf(Frota.getTotalCriados()));
        indicadores.put("total_androides_frota", String.valueOf(frota.tamanho()));
        indicadores.put("androides_ativos", String.valueOf(totalAtivos));
        indicadores.put("androides_desativados", String.valueOf(totalDesativados));

        for (Modelo modelo : Modelo.values()) {
            indicadores.put("modelo_" + modelo.name(), String.valueOf(frota.contarPorModelo(modelo)));
        }

        List<Androide> lista = frota.listar();
        Optional<Androide> maiorNivel = lista.stream().max(Comparator.comparingInt(Androide::getNivel));
        Optional<Androide> menorNivel = lista.stream().min(Comparator.comparingInt(Androide::getNivel));

        indicadores.put("androide_maior_nivel",
                maiorNivel.map(EstatisticasCsv::formatarResumoNivel).orElse("Nenhum"));
        indicadores.put("androide_menor_nivel",
                menorNivel.map(EstatisticasCsv::formatarResumoNivel).orElse("Nenhum"));

        indicadores.put("turno_atual", String.valueOf(turnoAtual));
        indicadores.put("unidades_tempo_turno", String.valueOf(unidadesTempoNoTurno));

        for (Insumo insumo : Insumo.values()) {
            indicadores.put("insumo_" + EstoqueCsv.nomeCsv(insumo),
                    String.valueOf(estoque.getOrDefault(insumo, 0)));
        }

        return indicadores;
    }

    private static String formatarResumoNivel(Androide androide) {
        return androide.getNome() + " (" + androide.getModelo() + ", nível " + androide.getNivel() + ")";
    }

    private static Map<Insumo, Integer> lerEstoqueAlmoxarifado() {
        EnumMap<Insumo, Integer> estoque = new EnumMap<>(Insumo.class);
        for (Insumo insumo : Insumo.values()) {
            try {
                estoque.put(insumo, Almoxarifado.verificaQuantidade(insumo));
            } catch (NullPointerException e) {
                estoque.put(insumo, 0);
            }
        }
        return estoque;
    }
}
