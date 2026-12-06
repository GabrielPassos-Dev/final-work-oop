package br.ufjf.dcc.oficina;

import br.ufjf.dcc.almoxarifado.Almoxarifado;
import br.ufjf.dcc.almoxarifado.Insumo;
import br.ufjf.dcc.androide.Androide;
import br.ufjf.dcc.exceptions.NaoPodeSerLubrificadoException;
import br.ufjf.dcc.habilidade.*;

public class Oficina {
    public static final int UNIDADES_POR_TURNO = 5;

    private final Frota frota = new Frota();
    private final Almoxarifado almoxarifado = new Almoxarifado();
    private int turno = 1;
    private int unidadesNoTurno = 0;


    public Oficina() {
    }

    // ---------- atividades: "faz e, se deu certo, conta tempo" ----------

    public void treinar(Androide a) {
        a.treinarCircuito();
        passarTempo();
    }

    public void mapear(Androide a) {
        a.mapearSetor();
        passarTempo();
    }

    public void diagnosticar(Androide a) {
        a.executarDiagnostico();
        passarTempo();
    }

    public void competir(Androide a) {
        a.disputarCompeticao();
        passarTempo();
    }

    public void recarregar(Androide a) {
        a.recarregar();
        passarTempo();
    }

    public void lubrificar(Androide androide, Insumo insumo) {
        if (!almoxarifado.temEstoque(insumo)) {
            throw new NaoPodeSerLubrificadoException("Não há " + insumo + " no almoxarifado.");
        }

        androide.lubrificar(insumo);
        almoxarifado.retirar(insumo);
        passarTempo();
    }

    // ---------- habilidades: usando a interface ----------

    public void voar(Voador v) {
        v.voar();
        passarTempo();
    }

    public void projetarHolograma(Holografico h) {
        h.projetarHolograma();
        passarTempo();
    }

    public void submergir(Submersivel s) {
        s.submergir();
        passarTempo();
    }

    public void executarAutoReparo(AutoReparavel r) {
        r.executarAutoReparo();
        passarTempo();
    }

    public void aprenderPorReforco(Autodidata d) {
        d.aprenderPorReforco();
        passarTempo();
    }

    // reposição não conta tempo

    public void reporAlmoxarifado() {
        almoxarifado.repor();
    }

    // ---------- passagem de tempo  ----------

    private void passarTempo() {
        unidadesNoTurno++;

        if (unidadesNoTurno == UNIDADES_POR_TURNO) {
            for (Androide a : frota.listar()) {
                a.sofrerDesgaste();
            }

            turno++;
            unidadesNoTurno = 0;
        }
    }

    // ---------- getters ----------

    public Frota getFrota() {
        return frota;
    }

    public Almoxarifado getAlmoxarifado() {
        return almoxarifado;
    }

    public int getTurno() {
        return turno;
    }

    public int getUnidadesNoTurno() {
        return unidadesNoTurno;
    }
}
