package br.ufjf.dcc;

import br.ufjf.dcc.almoxarifado.Insumo;
import br.ufjf.dcc.arquivo.AndroideCsv;
import br.ufjf.dcc.arquivo.EstoqueCsv;
import br.ufjf.dcc.oficina.Oficina;
import br.ufjf.dcc.ui.InterfaceOficina;

import java.util.Map;

public class Main {
    public static void main(String[] args) {
        Oficina oficina = new Oficina();

        System.out.println("Inicializando Oficina de Androides...");
        AndroideCsv.carregarIniciais(oficina.getFrota());

        Map<Insumo, Integer> estoqueInicial = EstoqueCsv.carregar(EstoqueCsv.ARQUIVO_INICIAL);
        for (Map.Entry<Insumo, Integer> item : estoqueInicial.entrySet()) {
            oficina.getAlmoxarifado().definirQuantidade(item.getKey(), item.getValue());
        }

        InterfaceOficina interfaceOficina = new InterfaceOficina(oficina);
        interfaceOficina.executar();
    }
}
