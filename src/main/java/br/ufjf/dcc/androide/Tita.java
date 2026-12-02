package br.ufjf.dcc.androide;

public class Tita extends Androide {

    protected Tita(String nome, int idade) {
        super(nome, idade);
        super.modelo = Modelo.TITA;
    }

    @Override
    protected void atualizarFirmware(){
        addBateria(5);
    }

    @Override
    public void disputarCompeticao() {
        if (aptoParaCompetir()){
            addExperiencia(65);
            rmBateria(20);
            rmLubrificacao(25);
            rmEstabilidade(10);
            realizouAtividade();
        }
    }

    @Override
    public void treinarCircuito() {
        if (aptoParaTreinarCircuito()){
            addExperiencia(40);
            rmBateria(15);
            rmLubrificacao(25);
            realizouAtividade();
        }
    }

    @Override
    public void mapearSetor() {
        if (aptoParaMapearSetor()){
            addExperiencia(25);
            rmBateria(10);
            rmLubrificacao(15);
            rmEstabilidade(5);
            realizouAtividade();
        }
    }

    @Override
    public void executarDiagnostico() {
        if (aptoParaExecutarDiagnostico()){
            addExperiencia(15);
            rmBateria(5);
            rmLubrificacao(10);
            realizouAtividade();
        }
    }
}
