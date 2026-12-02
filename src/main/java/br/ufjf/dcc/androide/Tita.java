package br.ufjf.dcc.androide;

public class Tita extends Androide {

    protected Tita(String nome, int idade) {
        super(nome, idade);
        super.modelo = Modelo.TITA;
    }
}
