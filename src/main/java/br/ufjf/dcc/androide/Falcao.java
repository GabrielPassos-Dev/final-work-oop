package br.ufjf.dcc.androide;

import br.ufjf.dcc.habilidade.Voador;

public class Falcao extends Androide implements Voador {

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

    @Override
    public void voar() {
        if (!super.verificarAtividade()) {
            System.out.println("Inpossivel de voar, androide: " + super.getNome() + " inativo");
            return;
        }

        super.addEstabilidade(10);
        super.realizouAtividade();
    }
}
