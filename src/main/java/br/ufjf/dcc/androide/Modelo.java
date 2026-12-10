package br.ufjf.dcc.androide;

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
