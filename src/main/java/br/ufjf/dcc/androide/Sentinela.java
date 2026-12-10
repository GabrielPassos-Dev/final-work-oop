package br.ufjf.dcc.androide;

/**
 * Modelo Sentinela: androide de vigilância noturna de baixo consumo.
 *
 * @author Lucas Nascimento (202535012)
 */
public class Sentinela extends Androide {

    Sentinela(String nome, int idade, int nivel, int experiencia,
              int bateria, int lubrificacao, int estabilidade) {
        super(Modelo.SENTINELA, nome, idade, nivel, experiencia, bateria, lubrificacao, estabilidade);
    }

    @Override protected Efeito efeitoTreino()      { return new Efeito(25, -10, -10, 0); }
    @Override protected Efeito efeitoMapeamento()  { return new Efeito(15, -5, -5, 5); }
    @Override protected Efeito efeitoDiagnostico() { return new Efeito(0, -5, -5, 15); }
    @Override protected Efeito efeitoCompeticao()  { return new Efeito(50, -15, -15, 5); }
    @Override protected Efeito desgastePorTurno()  { return new Efeito(0, -2, -2, -2); }
    @Override protected Efeito beneficioFirmware() { return new Efeito(0, 0, 5, 0); }
    @Override protected int valorRecarga()         { return 20; }
}
