package br.ufjf.dcc.androide;

import br.ufjf.dcc.habilidade.Holografico;

public class Holo extends Androide implements Holografico {
    private static final String ACAO_HABILIDADE = "projetar holograma";

    Holo(String nome, int idade, int nivel, int experiencia,
           int bateria, int lubrificacao, int estabilidade) {
        this(Modelo.HOLO, nome, idade, nivel, experiencia, bateria, lubrificacao, estabilidade);
    }

    protected Holo(Modelo modelo, String nome, int idade, int nivel, int experiencia,
                     int bateria, int lubrificacao, int estabilidade) {
        super(modelo, nome, idade, nivel, experiencia, bateria, lubrificacao, estabilidade);
    }

    @Override
    public void projetarHolograma() {
        exigirAtivo(ACAO_HABILIDADE);
        aplicarHabilidade(ACAO_HABILIDADE ,new Efeito(0, 0 ,0, 10));
    }

    @Override
    protected Efeito efeitoTreino() {
        return new Efeito(35, -25, -10, 0);
    }

    @Override
    protected Efeito efeitoMapeamento() {
        return new Efeito(20, -20, -5, 10);
    }

    @Override
    protected Efeito efeitoDiagnostico() {
        return new Efeito(0, -10, -5, 35);
    }

    @Override
    protected Efeito efeitoCompeticao() {
        return new Efeito(55, -35, -15, 15);
    }

    @Override
    protected Efeito desgastePorTurno() {
        return new Efeito(0, -8, -2, -3);
    }

    @Override
    protected Efeito beneficioFirmware() {
        return new Efeito(0, 0, 0, 5);
    }

    @Override
    protected int valorRecarga() {
        return 40;
    }
}
