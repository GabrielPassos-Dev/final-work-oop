package br.ufjf.dcc.oficina;

import br.ufjf.dcc.arquivo.EstoqueCsv;
import br.ufjf.dcc.exceptions.NaoPodeSerLubrificadoException;

import java.util.EnumMap;

/**
 * Gerencia o estoque de insumos de lubrificação da oficina.
 *
 * @author Lucas Nascimento (202535012)
 * @author Daniel Behrensdorf (202535003)
 * @author Gabriel Passos (202535024)
 */
public class Almoxarifado {
    public static final int LIMITE_REPOSICAO = 3;
    public static final int QUANTIDADE_REPOSICAO = 5;

    private final EnumMap<Insumo, Integer> estoque = new EnumMap<>(Insumo.class);

    public Almoxarifado() {
        for (Insumo insumo : Insumo.values()) {
            estoque.put(insumo, 0);
        }
    }

    public void carregarEstoque() {
        estoque.putAll(EstoqueCsv.importar());
    }

    public int getQuantidade(Insumo insumo) {
        return estoque.get(insumo);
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
