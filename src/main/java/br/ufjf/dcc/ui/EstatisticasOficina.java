package br.ufjf.dcc.ui;

import br.ufjf.dcc.almoxarifado.Almoxarifado;
import br.ufjf.dcc.almoxarifado.Insumo;
import br.ufjf.dcc.androide.Androide;
import br.ufjf.dcc.androide.Modelo;
import br.ufjf.dcc.oficina.Frota;
import br.ufjf.dcc.oficina.Oficina;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class EstatisticasOficina {
    private final Oficina oficina;

    public EstatisticasOficina(Oficina oficina) {
        this.oficina = oficina;
    }

    public void exibir() {
        Frota frota = oficina.getFrota();
        Almoxarifado almoxarifado = oficina.getAlmoxarifado();
        List<Androide> androides = frota.listar();

        long ativos = frota.contarAtivos();
        long desativados = frota.tamanho() - ativos;

        System.out.println("\n================ ESTATÍSTICAS DA OFICINA ================");
        System.out.println("Total de androides criados na execução: " + Frota.getTotalCriados());
        System.out.println("Androides atualmente na frota:        " + frota.tamanho());
        System.out.println("Androides ativos:                     " + ativos);
        System.out.println("Androides desativados:                " + desativados);
        System.out.printf("Turno atual:                          %d (%d/%d unidades de tempo)%n",
                oficina.getTurno(), oficina.getUnidadesNoTurno(), Oficina.UNIDADES_POR_TURNO);

        System.out.println("\n--- Quantidade por modelo ---");
        for (Modelo modelo : Modelo.values()) {
            System.out.printf("  %-16s: %d%n", modelo, frota.contarPorModelo(modelo));
        }

        System.out.println("\n--- Níveis da frota ---");
        if (androides.isEmpty()) {
            System.out.println("  Nenhum androide na frota.");
        } else {
            System.out.println("  Maior nível: " + formatarExtremosNivel(androides, true));
            System.out.println("  Menor nível: " + formatarExtremosNivel(androides, false));
        }

        System.out.println("\n--- Estoque do almoxarifado ---");
        for (Insumo insumo : Insumo.values()) {
            System.out.printf("  %-22s: %d unidade(s)%n", insumo.name(), almoxarifado.getQuantidade(insumo));
        }
        System.out.println("=========================================================");
    }

    public Map<String, String> gerarIndicadoresParaCsv() {
        Frota frota = oficina.getFrota();
        Almoxarifado almoxarifado = oficina.getAlmoxarifado();
        List<Androide> androides = frota.listar();

        long ativos = frota.contarAtivos();
        long desativados = frota.tamanho() - ativos;

        Map<String, String> indicadores = new LinkedHashMap<>();
        indicadores.put("total_androides_criados", String.valueOf(Frota.getTotalCriados()));
        indicadores.put("androides_na_frota", String.valueOf(frota.tamanho()));
        indicadores.put("androides_ativos", String.valueOf(ativos));
        indicadores.put("androides_desativados", String.valueOf(desativados));

        for (Modelo modelo : Modelo.values()) {
            indicadores.put("modelo_" + modelo.name(), String.valueOf(frota.contarPorModelo(modelo)));
        }

        if (androides.isEmpty()) {
            indicadores.put("maior_nivel", "N/A");
            indicadores.put("menor_nivel", "N/A");
        } else {
            indicadores.put("maior_nivel", formatarExtremosNivel(androides, true));
            indicadores.put("menor_nivel", formatarExtremosNivel(androides, false));
        }

        indicadores.put("turno_atual", String.valueOf(oficina.getTurno()));
        indicadores.put("unidades_no_turno", String.valueOf(oficina.getUnidadesNoTurno()));

        for (Insumo insumo : Insumo.values()) {
            indicadores.put("insumo_" + insumo.name(), String.valueOf(almoxarifado.getQuantidade(insumo)));
        }

        return indicadores;
    }

    private String formatarExtremosNivel(List<Androide> androides, boolean buscarMaior) {
        int nivelAlvo = androides.stream()
                .mapToInt(Androide::getNivel)
                .reduce(buscarMaior ? Integer::max : Integer::min)
                .orElse(0);

        String nomes = androides.stream()
                .filter(a -> a.getNivel() == nivelAlvo)
                .sorted(Comparator.comparing(Androide::getNome))
                .map(a -> a.getNome() + " (" + a.getModelo() + ")")
                .collect(Collectors.joining(", "));

        return "Nível " + nivelAlvo + " - " + nomes;
    }
}
