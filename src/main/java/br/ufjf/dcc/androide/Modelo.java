package br.ufjf.dcc.androide;

/**
 * Enumerador dos modelos de androides suportados pela oficina.
 *
 * @author Lucas Nascimento (202535012)
 */
public enum Modelo {
    FALCAO("Falcão"),
    FALCAO_ORBITAL("Falcão Orbital"),
    HOLO("Holo"),
    SENTINELA("Sentinela"),
    NAUTILUS("Nautilus"),
    TITA("Titã");

    private final String descricao;

    Modelo(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
