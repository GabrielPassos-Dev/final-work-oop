package br.ufjf.dcc.androide;

public class Sentinela extends Androide {

    protected Sentinela(String nome, int idade) {
        super(nome, idade);
        super.modelo = Modelo.SENTINELA;
    }

    @Override
    protected void atualizarFirmware(){
        addLubrificacao(5);
    }

    @Override
    public void disputarCompeticao() {
        if (aptoParaCompetir()){
            addExperiencia(50);
            rmBateria(15);
            rmLubrificacao(15);
            addEstabilidade(5);
            realizouAtividade();
        }
    }

    @Override
    public void treinarCircuito() {
        if (aptoParaTreinarCircuito()){
            addExperiencia(25);
            rmBateria(10);
            rmLubrificacao(10);
            realizouAtividade();
        }
    }

    @Override
    public void mapearSetor() {
        if (aptoParaMapearSetor()){
            addExperiencia(15);
            rmBateria(5);
            rmLubrificacao(5);
            addEstabilidade(5);
            realizouAtividade();
        }
    }

    @Override
    public void executarDiagnostico() {
        if (aptoParaExecutarDiagnostico()){
            addExperiencia(15);
            rmBateria(5);
            rmLubrificacao(5);
            realizouAtividade();
        }
    }
}
