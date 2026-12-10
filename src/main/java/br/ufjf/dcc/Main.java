package br.ufjf.dcc;

import br.ufjf.dcc.oficina.Oficina;
import br.ufjf.dcc.ui.InterfaceOficina;

/**
 * Ponto de entrada da aplicação de gestão da Oficina de Androides.
 *
 * @author Lucas Nascimento (202535012)
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("Inicializando Oficina de Androides...");
        Oficina oficina = new Oficina();
        new InterfaceOficina(oficina).executar();
    }
}
