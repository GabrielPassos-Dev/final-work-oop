package br.ufjf.dcc.oficina;

import br.ufjf.dcc.androide.Androide;
import br.ufjf.dcc.androide.Modelo;
import br.ufjf.dcc.arquivo.AndroideCsv;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Armazena e contabiliza a frota de androides da oficina sem permitir duplicatas.
 *
 * @author Gabriel Passos (202535024)
 * @author Daniel Behrensdorf (202535003)
 */
public class Frota {
    private static int totalCriados = 0;
    private final List<Androide> androides = new ArrayList<>();

    protected void carregarAndroides() {
        adicionarTodos(AndroideCsv.importar());
    }

    public void adicionarTodos(List<Androide> novos) {
        int adicionados = 0;
        for (Androide androide : novos) {
            if (adicionar(androide)) {
                adicionados++;
            } else {
                System.out.println("Androide duplicado ignorado: " + androide.getModelo()
                        + " " + androide.getNome() + " (idade " + androide.getIdade() + ").");
            }
        }
        System.out.println(adicionados + " androide(s) adicionado(s) à frota.");
    }

    public boolean adicionar(Androide androide) {
        if (androide == null || androides.contains(androide)) {
            return false;
        }
        androides.add(androide);
        totalCriados++;
        return true;
    }

    public boolean remover(Androide androide) {
        for (int i = 0; i < androides.size(); i++) {
            if (androides.get(i) == androide) {
                androides.remove(i);
                return true;
            }
        }
        return androides.remove(androide);
    }

    public List<Androide> listar() {
        return Collections.unmodifiableList(androides);
    }

    public boolean estaVazia() {
        return androides.isEmpty();
    }

    public int getTamanho() {
        return androides.size();
    }

    public long contarPorModelo(Modelo modelo) {
        return androides.stream().filter(a -> a.getModelo() == modelo).count();
    }

    public long contarAtivos() {
        return androides.stream().filter(Androide::isAtivo).count();
    }

    public long contarDesativados() {
        return getTamanho() - contarAtivos();
    }

    public static int getTotalCriados() {
        return totalCriados;
    }

    public Androide maiorNivel() {
        return androides.stream()
                .max(Comparator.comparingInt(Androide::getNivel))
                .orElseThrow(() -> new IllegalStateException("Frota vazia."));
    }

    public Androide menorNivel() {
        return androides.stream()
                .min(Comparator.comparingInt(Androide::getNivel))
                .orElseThrow(() -> new IllegalStateException("Frota vazia."));
    }
}
