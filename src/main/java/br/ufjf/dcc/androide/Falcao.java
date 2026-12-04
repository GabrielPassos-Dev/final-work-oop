package br.ufjf.dcc.androide;

import br.ufjf.dcc.habilidade.Voador;

public class Falcao extends Androide implements Voador {
    private static final String ACAO_HABILIDADE = "voar";

    Falcao(
            String nome, int idade, int nivel, int experiencia,
            int bateria, int lubrificacao, int estabilidade
    ) {
        this(Modelo.FALCAO, nome, idade, nivel, experiencia, bateria, lubrificacao, estabilidade);
    }

    protected Falcao(
            Modelo modelo, String nome, int idade, int nivel, int experiencia,
            int bateria, int lubrificacao, int estabilidade
    ) {
        super(modelo, nome, idade, nivel, experiencia, bateria, lubrificacao, estabilidade);
    }

    @Override
    protected Efeito efeitoTreino() {
        return new Efeito(45, -25, -15, 0);
    }

    @Override
    protected Efeito efeitoMapeamento() {
        return new Efeito(25, -15, -10, +5);
    }

    @Override
    protected Efeito efeitoDiagnostico() {
        return new Efeito(0, -10, -5, +20);
    }

    @Override
    protected Efeito efeitoCompeticao() {
        return new Efeito(70, -30, -20, +10);
    }

    @Override
    protected Efeito desgastePorTurno() {
        return new Efeito(0, -5, -4, -2);
    }

    @Override
    protected Efeito beneficioFirmware() {
        return new Efeito(0, +5, 0, 0);
    }

    @Override
    protected int valorRecarga() {
        return 30;
    }

    @Override
    public void voar() {
        exigirAtivo(ACAO_HABILIDADE);
        aplicarHabilidade(ACAO_HABILIDADE, new Efeito(0, 0, 0, +10));
    }
}
