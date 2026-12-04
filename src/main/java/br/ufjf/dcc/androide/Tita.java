package br.ufjf.dcc.androide;

import br.ufjf.dcc.habilidade.AutoReparavel;

public class Tita extends Androide implements AutoReparavel {
    private static final String ACAO_HABILIDADE = "executar auto reparo";

    Tita(String nome, int idade, int nivel, int experiencia,
         int bateria, int lubrificacao, int estabilidade) {
        this(Modelo.TITA, nome, idade, nivel, experiencia, bateria, lubrificacao, estabilidade);
    }

    protected Tita(Modelo modelo, String nome, int idade, int nivel, int experiencia,
                   int bateria, int lubrificacao, int estabilidade) {
        super(modelo, nome, idade, nivel, experiencia, bateria, lubrificacao, estabilidade);
    }

    @Override
    public void executarAutoReparo() {
        exigirAtivo(ACAO_HABILIDADE);
        aplicarHabilidade(ACAO_HABILIDADE, new Efeito(0, 0 ,30, 0));
    }

    @Override
    protected Efeito efeitoTreino() {
        return new Efeito(40, -15, -25, 0);
    }

    @Override
    protected Efeito efeitoMapeamento() {
        return new Efeito(25, -10, -15, -5);
    }

    @Override
    protected Efeito efeitoDiagnostico() {
        return new Efeito(0, -5, -10, 15);
    }

    @Override
    protected Efeito efeitoCompeticao() {
        return new Efeito(65, -20, -25, -10);
    }

    @Override
    protected Efeito desgastePorTurno() {
        return new Efeito(0, -3, -6, -1);
    }

    @Override
    protected Efeito beneficioFirmware() {
        return new Efeito(0, 5, 0, 0);
    }

    @Override
    protected int valorRecarga() {
        return 20;
    }
}
