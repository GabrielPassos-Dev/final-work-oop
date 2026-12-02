package br.ufjf.dcc.almoxarifado;

import br.ufjf.dcc.androide.Modelo;

import java.util.EnumMap;

public class Almoxarifado {
    private static final EnumMap<Insumo, Integer> estoque = new EnumMap<>(Insumo.class);

    public Almoxarifado() {
        for (Insumo i : Insumo.values()) estoque.put(i, 0);
    }

    public static int verificaQuantidade(Insumo insumo) {
        return estoque.get(insumo);
    }

    public static int getLubrificacaoPorInsumo(Insumo insumo){
        return switch (insumo) {
            case OLEO_AVIACAO, OLEO_SILICONE, GRAXA_ALTA_PRESSAO -> 35;
            case KIT_MANUTENCAO -> 50;
            default -> 20;
        };
    }

    public static boolean compativel(Insumo insumo, Modelo modelo) {
        if (insumo == Insumo.OLEO_SINTETICO_LEVE && modelo == Modelo.FALCAO_ORBITAL)
            return false;

        return switch (insumo) {
            case OLEO_SINTETICO_LEVE -> modelo == Modelo.FALCAO || modelo == Modelo.SENTINELA;

            case OLEO_AVIACAO -> modelo == Modelo.FALCAO || modelo == Modelo.FALCAO_ORBITAL;

            case LUBRIFICANTE_GRAFITE -> modelo == Modelo.HOLO || modelo == Modelo.FALCAO_ORBITAL;

            case OLEO_SILICONE -> modelo == Modelo.HOLO || modelo == Modelo.NAUTILUS;

            case GRAXA_LITIO -> modelo == Modelo.SENTINELA || modelo == Modelo.TITA;

            case GRAXA_ALTA_PRESSAO -> modelo == Modelo.TITA || modelo == Modelo.NAUTILUS;

            default -> true;
        };
    }
}
