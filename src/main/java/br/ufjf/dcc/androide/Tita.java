package br.ufjf.dcc.androide;

import br.ufjf.dcc.habilidade.AutoReparavel;

/**
 * Modelo Titã: androide industrial de carga pesada com capacidade de auto-reparo.
 *
 * @author Lucas Nascimento (202535012)
 * @author Daniel Behrensdorf (202535003)
 */
public class Tita extends Androide implements AutoReparavel {

    Tita(String nome, int idade, int nivel, int experiencia,
         int bateria, int lubrificacao, int estabilidade) {
        super(Modelo.TITA, nome, idade, nivel, experiencia, bateria, lubrificacao, estabilidade);
    }

    @Override protected Efeito efeitoTreino()      { return new Efeito(40, -15, -25, 0); }
    @Override protected Efeito efeitoMapeamento()  { return new Efeito(25, -10, -15, -5); }
    @Override protected Efeito efeitoDiagnostico() { return new Efeito(0, -5, -10, 15); }
    @Override protected Efeito efeitoCompeticao()  { return new Efeito(65, -20, -25, -10); }
    @Override protected Efeito desgastePorTurno()  { return new Efeito(0, -3, -6, -1); }
    @Override protected Efeito beneficioFirmware() { return new Efeito(0, 5, 0, 0); }
    @Override protected int valorRecarga()         { return 20; }

    @Override
    public void executarAutoReparo() {
        aplicarHabilidade("executar auto-reparo", new Efeito(0, 0, 30, 0));
    }
}
