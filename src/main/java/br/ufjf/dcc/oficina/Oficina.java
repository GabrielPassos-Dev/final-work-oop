package br.ufjf.dcc.oficina;

import br.ufjf.dcc.androide.Androide;
import br.ufjf.dcc.androide.Modelo;
import br.ufjf.dcc.arquivo.AndroideCsv;
import br.ufjf.dcc.arquivo.EstatisticasCsv;
import br.ufjf.dcc.exceptions.NaoPodeSerLubrificadoException;
import br.ufjf.dcc.habilidade.*;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Fachada central da oficina responsável por coordenar frota, almoxarifado,
 * atividades, passagem do tempo e geração de estatísticas.
 *
 * @author Gabriel Passos (202535024)
 */
public class Oficina {
    public static final int UNIDADES_POR_TURNO = 5;

    private final Frota frota = new Frota();
    private final Almoxarifado almoxarifado = new Almoxarifado();
    private int turno = 1;
    private int unidadesNoTurno = 0;

    public Oficina() {
        frota.carregarAndroides();
        almoxarifado.carregarEstoque();
    }

    // ---------- Atividades (cada execução bem-sucedida consome 1 unidade de tempo) ----------

    public void treinar(Androide a)     { a.treinarCircuito();     passarTempo(); }
    public void mapear(Androide a)      { a.mapearSetor();         passarTempo(); }
    public void diagnosticar(Androide a){ a.executarDiagnostico(); passarTempo(); }
    public void competir(Androide a)    { a.disputarCompeticao();  passarTempo(); }
    public void recarregar(Androide a)  { a.recarregar();          passarTempo(); }

    public void lubrificar(Androide androide, Insumo insumo) {
        if (!almoxarifado.temEstoque(insumo)) {
            throw new NaoPodeSerLubrificadoException("Não há " + insumo + " no almoxarifado.");
        }
        androide.lubrificar(insumo);
        almoxarifado.retirar(insumo);
        passarTempo();
    }

    // ---------- Habilidades especiais ----------

    public void voar(Voador v)                         { v.voar();               passarTempo(); }
    public void projetarHolograma(Holografico h)       { h.projetarHolograma();  passarTempo(); }
    public void submergir(Submersivel s)               { s.submergir();          passarTempo(); }
    public void executarAutoReparo(AutoReparavel r)    { r.executarAutoReparo(); passarTempo(); }
    public void aprenderPorReforco(Autodidata d)       { d.aprenderPorReforco(); passarTempo(); }

    // ---------- Administração, arquivos e estatísticas (não consomem tempo) ----------

    public boolean cadastrar(Modelo modelo, String nome, int idade) {
        return frota.adicionar(Androide.criar(modelo, nome, idade));
    }

    public boolean remover(Androide androide) {
        return frota.remover(androide);
    }

    public void reporAlmoxarifado() {
        almoxarifado.repor();
    }

    public void importarAndroides(Path caminho) {
        frota.adicionarTodos(AndroideCsv.importar(caminho));
    }

    public Path exportarAndroides() {
        return AndroideCsv.exportar(frota);
    }

    public Path exportarEstatisticas() {
        return EstatisticasCsv.exportar(gerarEstatisticas());
    }

    public Map<String, String> gerarEstatisticas() {
        Map<String, String> stats = new LinkedHashMap<>();
        stats.put("Total de androides criados", String.valueOf(Frota.getTotalCriados()));
        stats.put("Androides na frota", String.valueOf(frota.getTamanho()));
        stats.put("Androides ativos", String.valueOf(frota.contarAtivos()));
        stats.put("Androides desativados", String.valueOf(frota.contarDesativados()));
        stats.put("Turno atual", String.valueOf(turno));
        stats.put("Unidades de tempo usadas no turno", String.valueOf(unidadesNoTurno));
        for (Modelo modelo : Modelo.values()) {
            stats.put("Androides " + modelo, String.valueOf(frota.contarPorModelo(modelo)));
        }
        stats.put("Androide de maior nível",
                frota.estaVazia() ? "Nenhum androide na frota" : descrever(frota.maiorNivel()));
        stats.put("Androide de menor nível",
                frota.estaVazia() ? "Nenhum androide na frota" : descrever(frota.menorNivel()));
        for (Insumo insumo : Insumo.values()) {
            stats.put("Estoque de " + insumo, String.valueOf(almoxarifado.getQuantidade(insumo)));
        }
        return stats;
    }

    private static String descrever(Androide a) {
        return a.getNome() + " (" + a.getModelo() + ", nível " + a.getNivel() + ")";
    }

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

    public Frota getFrota()               { return frota; }
    public Almoxarifado getAlmoxarifado() { return almoxarifado; }
    public int getTurno()                 { return turno; }
    public int getUnidadesNoTurno()       { return unidadesNoTurno; }
}
