package br.ufjf.dcc.almoxarifado;

import br.ufjf.dcc.exceptions.NaoPodeSerLubrificadoException;

import java.util.EnumMap;

public class Almoxarifado {
    public static final int LIMITE_REPOSICAO = 3;
    public static final int QUANTIDADE_REPOSICAO = 5;

    private final EnumMap<Insumo, Integer> estoque = new EnumMap<>(Insumo.class);

    public Almoxarifado() {
        for (Insumo i : Insumo.values()) estoque.put(i, 0);
    }

    public int getQuantidade(Insumo insumo) {
        return estoque.get(insumo);
    }

    public void definirQuantidade(Insumo insumo, int quantidade) {
        if (quantidade < 0) {
            throw new IllegalArgumentException("Quantidade negativa: " + quantidade);
        }
        estoque.put(insumo, quantidade);
    }

    public boolean temEstoque(Insumo insumo) {
        return getQuantidade(insumo) > 0;
    }


    public void retirar(Insumo insumo) {
        if (!temEstoque(insumo)) {
            throw new NaoPodeSerLubrificadoException("Não há " + insumo + " no almoxarifado.");
        }
        estoque.put(insumo, getQuantidade(insumo) - 1);
    }

    public void repor() {
        for (Insumo insumo : Insumo.values()) {
            if (getQuantidade(insumo) < LIMITE_REPOSICAO) {
                estoque.put(insumo, getQuantidade(insumo) + QUANTIDADE_REPOSICAO);
            }
        }
    }
}
