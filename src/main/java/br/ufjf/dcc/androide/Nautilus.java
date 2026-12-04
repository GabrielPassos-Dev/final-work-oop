package br.ufjf.dcc.androide;

import br.ufjf.dcc.habilidade.Submersivel;

public class Nautilus extends Androide implements Submersivel {
    private static final String ACAO_HABILIDADE = "submergir";

    Nautilus(String nome, int idade, int nivel, int experiencia,
         int bateria, int lubrificacao, int estabilidade) {
        this(Modelo.NAUTILUS, nome, idade, nivel, experiencia, bateria, lubrificacao, estabilidade);
    }

    @Override
    public void submergir() {
        exigirAtivo(ACAO_HABILIDADE);
        aplicarHabilidade(ACAO_HABILIDADE, new Efeito(0, 0 ,0, 10));
    }

    protected Nautilus(Modelo modelo, String nome, int idade, int nivel, int experiencia,
                       int bateria, int lubrificacao, int estabilidade) {
        super(modelo, nome, idade, nivel, experiencia, bateria, lubrificacao, estabilidade);
    }

    @Override
    protected Efeito efeitoTreino() {
        return new Efeito(35, -15, -15, 0);
    }

    @Override
    protected Efeito efeitoMapeamento() {
        return new Efeito(20, -10, -10, 5);
    }

    @Override
    protected Efeito efeitoDiagnostico() {
        return new Efeito(0, -10, -5, 25);
    }

    @Override
    protected Efeito efeitoCompeticao() {
        return new Efeito(60, -20, -20, 10);
    }

    @Override
    protected Efeito desgastePorTurno() {
        return new Efeito(0, -4, -3, -2);
    }

    @Override
    protected Efeito beneficioFirmware() {
        return new Efeito(0, 3, 0, 3);
    }

    @Override
    protected int valorRecarga() {
        return 35;
    }

}
