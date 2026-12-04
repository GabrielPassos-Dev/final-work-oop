package br.ufjf.dcc.oficina;

import br.ufjf.dcc.androide.Androide;
import br.ufjf.dcc.androide.Modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Frota {
    private static int totalCriados = 0;

    private final List<Androide> androides = new ArrayList<>();

    public boolean adicionar(Androide androide) {
        if (androides.contains(androide)) {
            return false;
        }

        androides.add(androide);
        totalCriados++;
        return true;
    }

    public boolean remover(Androide androide) {
        return androides.remove(androide);
    }

    public List<Androide> listar() {
        return Collections.unmodifiableList(androides);
    }

    public boolean estaVazia() {
        return androides.isEmpty();
    }

    public int tamanho() {
        return androides.size();
    }

    public long contarPorModelo(Modelo modelo) {
        return androides.stream().filter(a -> a.getModelo() == modelo).count();
    }

    public long contarAtivos() {
        return androides.stream().filter(Androide::isAtivo).count();
    }

    public static int getTotalCriados() {
        return totalCriados;
    }

    // contarDesativados(), maiorNivel(), menorNivel(), buscarPorNome(String)
}
