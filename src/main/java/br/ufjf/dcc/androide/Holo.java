package br.ufjf.dcc.androide;

public class Holo extends Androide {

    protected Holo(String nome, int idade) {
        super(nome, idade);
        super.modelo = Modelo.HOLO;
    }
}
