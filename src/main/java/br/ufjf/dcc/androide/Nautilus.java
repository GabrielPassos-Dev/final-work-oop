package br.ufjf.dcc.androide;

public class Nautilus extends Androide {

    protected Nautilus(String nome, int idade) {
        super(nome, idade);
        super.modelo = Modelo.NAUTILUS;
    }
}
