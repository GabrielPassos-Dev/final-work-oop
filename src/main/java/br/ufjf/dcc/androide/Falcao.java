package br.ufjf.dcc.androide;

public class Falcao extends Androide {

    protected Falcao(String nome, int idade) {
        super(nome, idade);
        super.modelo = Modelo.FALCAO;
    }
}
