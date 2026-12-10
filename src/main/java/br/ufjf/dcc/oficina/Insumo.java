package br.ufjf.dcc.oficina;

import br.ufjf.dcc.androide.Modelo;

import java.util.Set;

/**
 * Enumerador dos insumos de lubrificação, seus ganhos e modelos compatíveis.
 *
 * @author Lucas Nascimento (202535012)
 * @author Gabriel Passos (202535024)
 */
public enum Insumo {
    OLEO_SINTETICO(20, Modelo.FALCAO, Modelo.SENTINELA),
    OLEO_AVIACAO(35, Modelo.FALCAO, Modelo.FALCAO_ORBITAL),
    LUBRIFICANTE_GRAFITE(20, Modelo.HOLO, Modelo.FALCAO_ORBITAL),
    OLEO_SILICONE(35, Modelo.HOLO, Modelo.NAUTILUS),
    GRAXA_LITIO(20, Modelo.SENTINELA, Modelo.TITA),
    GRAXA_ALTA_PRESSAO(35, Modelo.TITA, Modelo.NAUTILUS),
    KIT_MANUTENCAO(50, Modelo.values());

    private final int ganhoLubrificacao;
    private final Set<Modelo> compativeis;

    Insumo(int ganhoLubrificacao, Modelo... modelos) {
        this.ganhoLubrificacao = ganhoLubrificacao;
        this.compativeis = Set.of(modelos);
    }

    public int getGanhoLubrificacao() { return ganhoLubrificacao; }
    public boolean compativelCom(Modelo modelo) { return compativeis.contains(modelo); }
}
