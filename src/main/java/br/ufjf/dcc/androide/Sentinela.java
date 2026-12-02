package br.ufjf.dcc.androide;

public class Sentinela extends Androide {

    protected Sentinela(String nome, int idade) {
        super(nome, idade);
        super.modelo = Modelo.SENTINELA;
    }
}
