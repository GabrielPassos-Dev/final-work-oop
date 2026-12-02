package br.ufjf.dcc.androide;

public class Falcao extends Androide {

    protected Falcao(String nome, int idade) {
        super(nome, idade);
        super.modelo = Modelo.FALCAO;
    }

    @Override
    protected void acaoDeFirmware() {
        super.addBateria(5);
    }


    @Override
    public void treinarCircuito() {

    }

    @Override
    public void mapearSetor() {

    }

    @Override
    public void executarDiagnostico() {

    }

    @Override
    public void disputarCompeticao() {

    }
}
