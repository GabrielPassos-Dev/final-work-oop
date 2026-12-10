package br.ufjf.dcc;

import br.ufjf.dcc.oficina.Oficina;
import br.ufjf.dcc.ui.InterfaceOficina;

public class Main {
    public static void main(String[] args) {
        System.out.println("Inicializando Oficina de Androides...");
        Oficina oficina = new Oficina();
        new InterfaceOficina(oficina).executar();
    }
}
