package br.ufjf.dcc.androide;

public class Holo extends Androide {

    protected Holo(String nome, int idade) {
        super(nome, idade);
        super.modelo = Modelo.HOLO;
    }

    @Override
    protected void atualizarFirmware(){
        addEstabilidade(5);
    }

    @Override
    public void disputarCompeticao() {
        if (aptoParaCompetir()){
            addExperiencia(55);
            rmBateria(35);
            rmLubrificacao(15);
            addEstabilidade(15);
            realizouAtividade();
        }
    }

    @Override
    public void treinarCircuito() {
        if (aptoParaTreinarCircuito()){
            addExperiencia(35);
            rmBateria(25);
            rmLubrificacao(10);
            realizouAtividade();
        }
    }

    @Override
    public void mapearSetor() {
        if (aptoParaMapearSetor()){
            addExperiencia(20);
            rmBateria(20);
            rmLubrificacao(5);
            addEstabilidade(10);
            realizouAtividade();
        }
    }

    @Override
    public void executarDiagnostico() {
        if (aptoParaExecutarDiagnostico()){
            addExperiencia(35);
            rmBateria(10);
            rmLubrificacao(5);
            realizouAtividade();
        }
    }
}
