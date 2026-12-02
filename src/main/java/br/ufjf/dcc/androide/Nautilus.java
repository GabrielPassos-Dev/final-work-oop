package br.ufjf.dcc.androide;

public class Nautilus extends Androide {

    protected Nautilus(String nome, int idade) {
        super(nome, idade);
        super.modelo = Modelo.NAUTILUS;
    }

    @Override
    protected void atualizarFirmware(){
        addBateria(3);
        addEstabilidade(3);
    }

    @Override
    public void disputarCompeticao() {
        if (aptoParaCompetir()){
            addExperiencia(60);
            rmBateria(20);
            rmLubrificacao(20);
            addEstabilidade(10);
            realizouAtividade();
        }
    }

    @Override
    public void treinarCircuito() {
        if (aptoParaTreinarCircuito()){
            addExperiencia(35);
            rmBateria(15);
            rmLubrificacao(15);
            realizouAtividade();
        }
    }

    @Override
    public void mapearSetor() {
        if (aptoParaMapearSetor()){
            addExperiencia(20);
            rmBateria(10);
            rmLubrificacao(10);
            addEstabilidade(5);
            realizouAtividade();
        }
    }

    @Override
    public void executarDiagnostico() {
        if (aptoParaExecutarDiagnostico()){
            addExperiencia(25);
            rmBateria(10);
            rmLubrificacao(5);
            realizouAtividade();
        }
    }
}
