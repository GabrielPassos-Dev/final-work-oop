package br.ufjf.dcc.ui;

import br.ufjf.dcc.androide.Androide;
import br.ufjf.dcc.androide.Modelo;
import br.ufjf.dcc.arquivo.LeitorCsv;
import br.ufjf.dcc.exceptions.ArquivoInvalidoException;
import br.ufjf.dcc.habilidade.*;
import br.ufjf.dcc.oficina.Almoxarifado;
import br.ufjf.dcc.oficina.Frota;
import br.ufjf.dcc.oficina.Insumo;
import br.ufjf.dcc.oficina.Oficina;

import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Interface de console com o menu interativo das 18 ações do sistema.
 *
 * @author Lucas Nascimento (202535012)
 */
public class InterfaceOficina {
    private final Oficina oficina;
    private final LeitorTerminal leitor = new LeitorTerminal();

    public InterfaceOficina(Oficina oficina) {
        this.oficina = oficina;
    }

    public void executar() {
        boolean executando = true;
        try {
            while (executando) {
                exibirMenuPrincipal();
                int opcao = leitor.lerInteiroNoIntervalo("Escolha uma opção (1 a 18): ", 1, 18);

                switch (opcao) {
                    case 1  -> cadastrarAndroide();
                    case 2  -> listarAndroides();
                    case 3  -> removerAndroide();
                    case 4  -> exibirInformacoesAndroide();
                    case 5  -> exibirEstadoAtualAndroide();
                    case 6  -> realizarAtividade("Treinar no Circuito", 6);
                    case 7  -> realizarAtividade("Mapear Setor", 7);
                    case 8  -> realizarAtividade("Executar Diagnóstico", 8);
                    case 9  -> lubrificarAndroide();
                    case 10 -> realizarAtividade("Recarregar", 10);
                    case 11 -> realizarAtividade("Disputar Competição de Robótica", 11);
                    case 12 -> usarHabilidadeEspecial();
                    case 13 -> reporAlmoxarifado();
                    case 14 -> exibirEstatisticas();
                    case 15 -> exportarEstatisticas();
                    case 16 -> importarAndroides();
                    case 17 -> exportarAndroides();
                    case 18 -> {
                        System.out.println("\nEncerrando o Sistema da Oficina de Androides. Até logo!");
                        executando = false;
                    }
                }

                if (executando) {
                    leitor.aguardarEnter();
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nEntrada encerrada. Finalizando o sistema.");
        }
    }

    private void exibirMenuPrincipal() {
        Frota frota = oficina.getFrota();
        System.out.println("\n========================================================");
        System.out.println("       OFICINA DE ANDROIDES - GESTÃO DA FROTA");
        System.out.printf("  Turno: %d | Tempo: %d/%d | Frota: %d (%d ativos)%n",
                oficina.getTurno(), oficina.getUnidadesNoTurno(), Oficina.UNIDADES_POR_TURNO,
                frota.getTamanho(), frota.contarAtivos());
        System.out.println("========================================================");
        System.out.println("  [Frota e Consultas]");
        System.out.println("   1. Cadastrar Androide");
        System.out.println("   2. Listar Androides Cadastrados");
        System.out.println("   3. Remover Androide");
        System.out.println("   4. Exibir Informações do Androide");
        System.out.println("   5. Exibir Estado Atual do Androide");
        System.out.println("  [Atividades e Manutenção (1 unidade de tempo)]");
        System.out.println("   6. Treinar no Circuito");
        System.out.println("   7. Mapear Setor");
        System.out.println("   8. Executar Diagnóstico");
        System.out.println("   9. Lubrificar");
        System.out.println("  10. Recarregar");
        System.out.println("  11. Disputar Competição de Robótica");
        System.out.println("  12. Usar Habilidade Especial");
        System.out.println("  [Almoxarifado, Estatísticas e Arquivos]");
        System.out.println("  13. Repor Almoxarifado");
        System.out.println("  14. Exibir Estatísticas");
        System.out.println("  15. Exportar Estatísticas (CSV)");
        System.out.println("  16. Importar Androides (CSV)");
        System.out.println("  17. Exportar Androides (CSV)");
        System.out.println("  18. Encerrar Sistema");
        System.out.println("========================================================");
    }

    private void cadastrarAndroide() {
        System.out.println("\n--- Cadastrar Novo Androide ---");
        Modelo[] modelos = Modelo.values();
        for (int i = 0; i < modelos.length; i++) {
            System.out.printf("  %d. %s%n", i + 1, modelos[i]);
        }
        System.out.println("  0. Cancelar");

        int escolha = leitor.lerInteiroNoIntervalo("Selecione o modelo: ", 0, modelos.length);
        if (escolha == 0) {
            System.out.println("Cadastro cancelado.");
            return;
        }

        String nome;
        while (true) {
            nome = leitor.lerTextoNaoVazio("Nome do androide: ");
            if (!nome.contains(";")) {
                break;
            }
            System.out.println("O nome não pode conter ';'. Tente novamente.");
        }
        int idade = leitor.lerInteiroNaoNegativo("Idade do androide (anos): ");

        try {
            if (oficina.cadastrar(modelos[escolha - 1], nome, idade)) {
                List<Androide> lista = oficina.getFrota().listar();
                System.out.println("Androide cadastrado com sucesso:");
                lista.get(lista.size() - 1).informacoes();
            } else {
                System.out.println("Cadastro não realizado: já existe um androide idêntico na frota.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Erro ao cadastrar androide: " + e.getMessage());
        }
    }

    private void listarAndroides() {
        List<Androide> lista = oficina.getFrota().listar();
        System.out.println("\n--- Androides Cadastrados (" + lista.size() + ") ---");
        if (lista.isEmpty()) {
            System.out.println("Nenhum androide cadastrado na frota.");
            return;
        }
        for (int i = 0; i < lista.size(); i++) {
            System.out.printf(" [%2d] %s%n", i + 1, lista.get(i));
        }
    }

    private void removerAndroide() {
        Androide escolhido = selecionarAndroide("Remover Androide");
        if (escolhido == null) return;

        if (oficina.remover(escolhido)) {
            System.out.printf("Androide '%s' (%s) removido da frota.%n",
                    escolhido.getNome(), escolhido.getModelo());
        } else {
            System.out.println("Não foi possível remover o androide selecionado.");
        }
    }

    private void exibirInformacoesAndroide() {
        Androide escolhido = selecionarAndroide("Exibir Informações do Androide");
        if (escolhido == null) return;
        System.out.println("\n--- Informações do Androide ---");
        escolhido.informacoes();
    }

    private void exibirEstadoAtualAndroide() {
        Androide escolhido = selecionarAndroide("Exibir Estado Atual do Androide");
        if (escolhido == null) return;
        System.out.printf("%n--- Estado Atual: %s (%s) ---%n",
                escolhido.getNome(), escolhido.getModelo());
        escolhido.estadoAtual();
    }

    private void realizarAtividade(String titulo, int opcao) {
        Androide escolhido = selecionarAndroide(titulo);
        if (escolhido == null) return;

        executarComFeedback(escolhido, titulo, () -> {
            switch (opcao) {
                case 6  -> oficina.treinar(escolhido);
                case 7  -> oficina.mapear(escolhido);
                case 8  -> oficina.diagnosticar(escolhido);
                case 10 -> oficina.recarregar(escolhido);
                case 11 -> oficina.competir(escolhido);
            }
        });
    }

    private void lubrificarAndroide() {
        Androide escolhido = selecionarAndroide("Lubrificar Androide");
        if (escolhido == null) return;

        Almoxarifado almoxarifado = oficina.getAlmoxarifado();
        Insumo[] insumos = Insumo.values();

        System.out.printf("%n--- Escolha o Insumo para %s (%s | Lubrificação: %d) ---%n",
                escolhido.getNome(), escolhido.getModelo(), escolhido.getLubrificacao());
        for (int i = 0; i < insumos.length; i++) {
            Insumo insumo = insumos[i];
            String compat = insumo.compativelCom(escolhido.getModelo()) ? "Compatível" : "Incompatível";
            System.out.printf("  %d. %-21s (+%d Lub) | %-12s | Estoque: %d%n",
                    i + 1, insumo.name(), insumo.getGanhoLubrificacao(), compat,
                    almoxarifado.getQuantidade(insumo));
        }
        System.out.println("  0. Cancelar");

        int escolha = leitor.lerInteiroNoIntervalo("Selecione o insumo: ", 0, insumos.length);
        if (escolha == 0) {
            System.out.println("Lubrificação cancelada.");
            return;
        }
        Insumo selecionado = insumos[escolha - 1];
        executarComFeedback(escolhido, "Lubrificação com " + selecionado.name(),
                () -> oficina.lubrificar(escolhido, selecionado));
    }

    private void usarHabilidadeEspecial() {
        Androide escolhido = selecionarAndroide("Usar Habilidade Especial");
        if (escolhido == null) return;

        List<String> habilidades = new ArrayList<>();
        if (escolhido instanceof Voador)        habilidades.add("Voar (+10 Estabilidade)");
        if (escolhido instanceof Holografico)   habilidades.add("Projetar Holograma (+10 Estabilidade)");
        if (escolhido instanceof Submersivel)   habilidades.add("Submergir (+10 Estabilidade)");
        if (escolhido instanceof AutoReparavel) habilidades.add("Executar Auto-Reparo (+30 Lubrificação)");
        if (escolhido instanceof Autodidata)    habilidades.add("Aprender por Reforço (+40 XP)");

        if (habilidades.isEmpty()) {
            System.out.printf("O modelo %s (%s) não possui habilidades especiais.%n",
                    escolhido.getModelo(), escolhido.getNome());
            return;
        }

        System.out.printf("%n--- Habilidades Especiais de %s (%s) ---%n",
                escolhido.getNome(), escolhido.getModelo());
        for (int i = 0; i < habilidades.size(); i++) {
            System.out.printf("  %d. %s%n", i + 1, habilidades.get(i));
        }
        System.out.println("  0. Cancelar");

        int escolha = leitor.lerInteiroNoIntervalo("Escolha a habilidade: ", 0, habilidades.size());
        if (escolha == 0) {
            System.out.println("Operação cancelada.");
            return;
        }

        String selecionada = habilidades.get(escolha - 1);
        executarComFeedback(escolhido, selecionada, () -> {
            if (selecionada.startsWith("Voar"))                oficina.voar((Voador) escolhido);
            else if (selecionada.startsWith("Projetar"))       oficina.projetarHolograma((Holografico) escolhido);
            else if (selecionada.startsWith("Submergir"))      oficina.submergir((Submersivel) escolhido);
            else if (selecionada.startsWith("Executar"))       oficina.executarAutoReparo((AutoReparavel) escolhido);
            else if (selecionada.startsWith("Aprender"))       oficina.aprenderPorReforco((Autodidata) escolhido);
        });
    }

    private void reporAlmoxarifado() {
        Almoxarifado almoxarifado = oficina.getAlmoxarifado();
        Insumo[] insumos = Insumo.values();
        int[] antes = new int[insumos.length];
        for (int i = 0; i < insumos.length; i++) {
            antes[i] = almoxarifado.getQuantidade(insumos[i]);
        }

        oficina.reporAlmoxarifado();

        System.out.println("\n--- Reposição do Almoxarifado (< 3 recebe +5) ---");
        for (int i = 0; i < insumos.length; i++) {
            System.out.printf("  %-22s: %2d -> %2d%n",
                    insumos[i].name(), antes[i], almoxarifado.getQuantidade(insumos[i]));
        }
    }

    private void exibirEstatisticas() {
        System.out.println("\n================ ESTATÍSTICAS DA OFICINA ================");
        for (Map.Entry<String, String> item : oficina.gerarEstatisticas().entrySet()) {
            System.out.printf("  %-34s: %s%n", item.getKey(), item.getValue());
        }
        System.out.println("=========================================================");
    }

    private void exportarEstatisticas() {
        System.out.println("\n--- Exportar Estatísticas (CSV) ---");
        Path arquivo = oficina.exportarEstatisticas();
        System.out.println(arquivo != null
                ? "Estatísticas exportadas para: " + arquivo
                : "Não foi possível exportar as estatísticas.");
    }

    private void importarAndroides() {
        System.out.println("\n--- Importar Androides (CSV) ---");
        String texto = leitor.lerLinha("Caminho do arquivo CSV (ou 0 para cancelar): ");
        if (texto.isBlank() || texto.equals("0")) {
            System.out.println("Importação cancelada.");
            return;
        }
        try {
            Path caminho = LeitorCsv.validarArquivo(texto);
            oficina.importarAndroides(caminho);
        } catch (ArquivoInvalidoException | InvalidPathException e) {
            System.out.println("Erro ao importar arquivo: " + e.getMessage());
        }
    }

    private void exportarAndroides() {
        System.out.println("\n--- Exportar Androides (CSV) ---");
        Path arquivo = oficina.exportarAndroides();
        System.out.println(arquivo != null
                ? "Frota exportada para: " + arquivo
                : "Não foi possível exportar a frota.");
    }

    private Androide selecionarAndroide(String titulo) {
        List<Androide> lista = oficina.getFrota().listar();
        if (lista.isEmpty()) {
            System.out.println("\nNenhum androide cadastrado na frota.");
            return null;
        }

        System.out.println("\n--- " + titulo + " ---");
        for (int i = 0; i < lista.size(); i++) {
            System.out.printf(" [%2d] %s%n", i + 1, lista.get(i));
        }
        System.out.println(" [ 0] Cancelar");

        int indice = leitor.lerInteiroNoIntervalo("Selecione o androide pelo número: ", 0, lista.size());
        if (indice == 0) {
            System.out.println("Operação cancelada.");
            return null;
        }
        return lista.get(indice - 1);
    }

    private void executarComFeedback(Androide androide, String nomeAtividade, Runnable acao) {
        int nivelAntes = androide.getNivel();
        int turnoAntes = oficina.getTurno();
        long ativosAntes = oficina.getFrota().contarAtivos();

        try {
            acao.run();
            System.out.printf("%nAtividade '%s' concluída para %s!%n", nomeAtividade, androide.getNome());

            if (androide.getNivel() > nivelAntes) {
                System.out.printf("Subiu do nível %d para %d e recebeu atualização de firmware!%n",
                        nivelAntes, androide.getNivel());
            }
            if (oficina.getTurno() > turnoAntes) {
                System.out.printf("Fim do turno %d! Desgaste natural aplicado aos ativos. Turno atual: %d.%n",
                        turnoAntes, oficina.getTurno());
                long ativosDepois = oficina.getFrota().contarAtivos();
                if (ativosDepois < ativosAntes) {
                    System.out.printf("ATENÇÃO: %d androide(s) desativado(s)!%n", ativosAntes - ativosDepois);
                }
            } else if (!androide.isAtivo()) {
                System.out.printf("ATENÇÃO: %s atingiu integridade 0 e foi DESATIVADO!%n", androide.getNome());
            }

            System.out.println("Estado atualizado:");
            androide.informacoes();
        } catch (RuntimeException e) {
            System.out.println("\nAtividade não realizada: " + e.getMessage());
        }
    }
}
