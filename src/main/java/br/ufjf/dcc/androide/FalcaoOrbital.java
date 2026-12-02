package br.ufjf.dcc.androide;

public class FalcaoOrbital extends Falcao {

    protected FalcaoOrbital(String nome, int idade) {
        super(nome, idade);
        super.modelo = Modelo.FALCAO_ORBITAL;
    }
}
