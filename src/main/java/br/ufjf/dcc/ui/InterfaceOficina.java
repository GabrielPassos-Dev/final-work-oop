package br.ufjf.dcc.ui;

import br.ufjf.dcc.almoxarifado.Almoxarifado;
import br.ufjf.dcc.almoxarifado.Insumo;
import br.ufjf.dcc.androide.Androide;
import br.ufjf.dcc.androide.Modelo;
import br.ufjf.dcc.arquivo.AndroideCsv;
import br.ufjf.dcc.arquivo.EstatisticasCsv;
import br.ufjf.dcc.habilidade.*;
import br.ufjf.dcc.oficina.Frota;
import br.ufjf.dcc.oficina.Oficina;

import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

public class InterfaceOficina {
    private record OpcaoHabilidade(String descricao, Runnable acao) {
    }

    private final Oficina oficina;
    private final LeitorTerminal leitor;
    private final EstatisticasOficina estatisticas;

    public InterfaceOficina(Oficina oficina) {
        this.oficina = oficina;
        this.leitor = new LeitorTerminal();
        this.estatisticas = new EstatisticasOficina(oficina);
    }

    public void executar() {
        boolean executando = true;
        try {
            while (executando) {
                exibirMenuPrincipal();
                int opcao = leitor.lerInteiroNoIntervalo("Escolha uma opção (1 a 18): ", 1, 18);

                switch (opcao) {
                    case 1 -> cadastrarAndroide();
                    case 2 -> listarAndroides();
                    case 3 -> removerAndroide();
                    case 4 -> exibirInformacoesAndroide();
                    case 5 -> exibirEstadoAtualAndroide();
                    case 6 -> treinarCircuito();
                    case 7 -> mapearSetor();
                    case 8 -> executarDiagnostico();
                    case 9 -> lubrificarAndroide();
                    case 10 -> recarregarAndroide();
                    case 11 -> disputarCompeticao();
                    case 12 -> usarHabilidadeEspecial();
                    case 13 -> reporAlmoxarifado();
                    case 14 -> estatisticas.exibir();
                    case 15 -> exportarEstatisticas();
                    case 16 -> importarAndroides();
                    case 17 -> exportarAndroides();
                    case 18 -> {
                        System.out.println("\nEncerrando o Sistema de Gestão da Oficina de Androides. Até logo!");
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
                oficina.getTurno(),
                oficina.getUnidadesNoTurno(),
                Oficina.UNIDADES_POR_TURNO,
                frota.tamanho(),
                frota.contarAtivos());
        System.out.println("========================================================");
        System.out.println("  [Frota e Consultas]");
        System.out.println("   1. Cadastrar Androide");
        System.out.println("   2. Listar Androides Cadastrados");
        System.out.println("   3. Remover Androide");
        System.out.println("   4. Exibir Informações do Androide");
        System.out.println("   5. Exibir Estado Atual do Androide");
        System.out.println("  [Atividades e Manutenção (consomem 1 un. de tempo)]");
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
        Modelo modelo = modelos[escolha - 1];

        String nome;
        while (true) {
            nome = leitor.lerTextoNaoVazio("Nome do androide: ");
            if (nome.contains(";") || nome.contains(".")) {
                System.out.println("O nome não pode conter '.' nem ';'. Tente novamente.");
                continue;
            }
            break;
        }

        int idade = leitor.lerInteiroNaoNegativo("Idade do androide (anos): ");

        try {
            Androide novo = Androide.criar(modelo, nome, idade);
            if (oficina.getFrota().adicionar(novo)) {
                System.out.println("Androide cadastrado com sucesso:");
                novo.informacoes();
                System.out.println();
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
            System.out.printf("  [%2d] %s%n", i + 1, lista.get(i));
        }
    }

    private void removerAndroide() {
        Androide escolhido = selecionarAndroide("Remover Androide");
        if (escolhido == null) {
            return;
        }

        if (oficina.getFrota().remover(escolhido)) {
            System.out.printf("Androide '%s' (%s) removido da frota.%n",
                    escolhido.getNome(), escolhido.getModelo());
        } else {
            System.out.println("Não foi possível remover o androide selecionado.");
        }
    }

    private void exibirInformacoesAndroide() {
        Androide escolhido = selecionarAndroide("Exibir Informações do Androide");
        if (escolhido == null) {
            return;
        }
        System.out.println("\n--- Informações do Androide ---");
        escolhido.informacoes();
        System.out.println();
    }

    private void exibirEstadoAtualAndroide() {
        Androide escolhido = selecionarAndroide("Exibir Estado Atual do Androide");
        if (escolhido == null) {
            return;
        }
        System.out.printf("%n--- Estado Atual: %s (%s) ---%n",
                escolhido.getNome(), escolhido.getModelo());
        escolhido.estadoAtual();
    }

    private void treinarCircuito() {
        Androide escolhido = selecionarAndroide("Treinar no Circuito");
        if (escolhido == null) {
            return;
        }
        executarAtividadeComTempo(escolhido, "Treino no circuito", () -> oficina.treinar(escolhido));
    }

    private void mapearSetor() {
        Androide escolhido = selecionarAndroide("Mapear Setor");
        if (escolhido == null) {
            return;
        }
        executarAtividadeComTempo(escolhido, "Mapeamento de setor", () -> oficina.mapear(escolhido));
    }

    private void executarDiagnostico() {
        Androide escolhido = selecionarAndroide("Executar Diagnóstico");
        if (escolhido == null) {
            return;
        }
        executarAtividadeComTempo(escolhido, "Diagnóstico completo", () -> oficina.diagnosticar(escolhido));
    }

    private void lubrificarAndroide() {
        Androide escolhido = selecionarAndroide("Lubrificar Androide");
        if (escolhido == null) {
            return;
        }

        Almoxarifado almoxarifado = oficina.getAlmoxarifado();
        Insumo[] insumos = Insumo.values();

        System.out.printf("%n--- Escolha o Insumo para %s (%s | Lubrificação atual: %d) ---%n",
                escolhido.getNome(), escolhido.getModelo(), escolhido.getLubrificacao());
        for (int i = 0; i < insumos.length; i++) {
            Insumo insumo = insumos[i];
            String compat = insumo.compativelCom(escolhido.getModelo()) ? "Compatível" : "Incompatível";
            int qtd = almoxarifado.getQuantidade(insumo);
            System.out.printf("  %d. %-21s (+%d Lub) | %-12s | Estoque: %d%n",
                    i + 1, insumo.name(), insumo.getGanhoLubrificacao(), compat, qtd);
        }
        System.out.println("  0. Cancelar");

        int escolha = leitor.lerInteiroNoIntervalo("Selecione o insumo: ", 0, insumos.length);
        if (escolha == 0) {
            System.out.println("Lubrificação cancelada.");
            return;
        }

        Insumo selecionado = insumos[escolha - 1];
        executarAtividadeComTempo(escolhido, "Lubrificação com " + selecionado.name(),
                () -> oficina.lubrificar(escolhido, selecionado));
    }

    private void recarregarAndroide() {
        Androide escolhido = selecionarAndroide("Recarregar Androide");
        if (escolhido == null) {
            return;
        }
        executarAtividadeComTempo(escolhido, "Recarga de bateria", () -> oficina.recarregar(escolhido));
    }

    private void disputarCompeticao() {
        Androide escolhido = selecionarAndroide("Disputar Competição de Robótica");
        if (escolhido == null) {
            return;
        }
        executarAtividadeComTempo(escolhido, "Competição de robótica", () -> oficina.competir(escolhido));
    }

    private void usarHabilidadeEspecial() {
        Androide escolhido = selecionarAndroide("Usar Habilidade Especial");
        if (escolhido == null) {
            return;
        }

        List<OpcaoHabilidade> habilidades = listarHabilidadesDisponiveis(escolhido);
        if (habilidades.isEmpty()) {
            System.out.printf("O modelo %s (%s) não possui habilidades especiais.%n",
                    escolhido.getModelo(), escolhido.getNome());
            return;
        }

        System.out.printf("%n--- Habilidades Especiais de %s (%s) ---%n",
                escolhido.getNome(), escolhido.getModelo());
        for (int i = 0; i < habilidades.size(); i++) {
            System.out.printf("  %d. %s%n", i + 1, habilidades.get(i).descricao());
        }
        System.out.println("  0. Cancelar");

        int escolha = leitor.lerInteiroNoIntervalo("Escolha a habilidade: ", 0, habilidades.size());
        if (escolha == 0) {
            System.out.println("Operação cancelada.");
            return;
        }

        OpcaoHabilidade selecionada = habilidades.get(escolha - 1);
        executarAtividadeComTempo(escolhido, "Habilidade especial", selecionada.acao());
    }

    private List<OpcaoHabilidade> listarHabilidadesDisponiveis(Androide androide) {
        List<OpcaoHabilidade> opcoes = new ArrayList<>();
        if (androide instanceof Voador voador) {
            opcoes.add(new OpcaoHabilidade("Voar [voar()] -> +10 Estabilidade",
                    () -> oficina.voar(voador)));
        }
        if (androide instanceof Holografico holografico) {
            opcoes.add(new OpcaoHabilidade("Projetar Holograma [projetarHolograma()] -> +10 Estabilidade",
                    () -> oficina.projetarHolograma(holografico)));
        }
        if (androide instanceof Submersivel submersivel) {
            opcoes.add(new OpcaoHabilidade("Submergir [submergir()] -> +10 Estabilidade",
                    () -> oficina.submergir(submersivel)));
        }
        if (androide instanceof AutoReparavel autoReparavel) {
            opcoes.add(new OpcaoHabilidade("Executar Auto-Reparo [executarAutoReparo()] -> +30 Lubrificação",
                    () -> oficina.executarAutoReparo(autoReparavel)));
        }
        if (androide instanceof Autodidata autodidata) {
            opcoes.add(new OpcaoHabilidade("Aprender por Reforço [aprenderPorReforco()] -> +40 XP (1x por faixa de 10 níveis)",
                    () -> oficina.aprenderPorReforco(autodidata)));
        }
        return opcoes;
    }

    private void reporAlmoxarifado() {
        Almoxarifado almoxarifado = oficina.getAlmoxarifado();
        System.out.println("\n--- Reposição do Almoxarifado ---");
        System.out.println("Regra: insumos com menos de 3 unidades recebem +5 unidades.");

        int[] antes = new int[Insumo.values().length];
        Insumo[] insumos = Insumo.values();
        for (int i = 0; i < insumos.length; i++) {
            antes[i] = almoxarifado.getQuantidade(insumos[i]);
        }

        oficina.reporAlmoxarifado();

        for (int i = 0; i < insumos.length; i++) {
            int depois = almoxarifado.getQuantidade(insumos[i]);
            System.out.printf("  %-22s: %2d -> %2d%n", insumos[i].name(), antes[i], depois);
        }
    }

    private void exportarEstatisticas() {
        System.out.println("\n--- Exportar Estatísticas (CSV) ---");
        Map<String, String> indicadores = estatisticas.gerarIndicadoresParaCsv();
        Path arquivo = EstatisticasCsv.exportar(indicadores);
        if (arquivo != null) {
            System.out.println("Estatísticas exportadas com sucesso para: " + arquivo);
        } else {
            System.out.println("Não foi possível exportar as estatísticas.");
        }
    }

    private void importarAndroides() {
        System.out.println("\n--- Importar Androides (CSV) ---");
        String caminhoTexto = leitor.lerLinha("Informe o caminho do arquivo CSV (ou 0 para cancelar): ");
        if (caminhoTexto.isBlank() || caminhoTexto.equals("0")) {
            System.out.println("Importação cancelada.");
            return;
        }

        try {
            Path caminho = Path.of(caminhoTexto);
            AndroideCsv.importar(caminho, oficina.getFrota());
        } catch (InvalidPathException e) {
            System.out.println("Caminho inválido: " + e.getMessage());
        }
    }

    private void exportarAndroides() {
        System.out.println("\n--- Exportar Androides (CSV) ---");
        Path arquivo = AndroideCsv.exportar(oficina.getFrota());
        if (arquivo != null) {
            System.out.println("Frota exportada com sucesso para: " + arquivo);
        } else {
            System.out.println("Não foi possível exportar a frota.");
        }
    }

    private Androide selecionarAndroide(String titulo) {
        List<Androide> lista = oficina.getFrota().listar();
        if (lista.isEmpty()) {
            System.out.println("\nNenhum androide cadastrado na frota.");
            return null;
        }

        System.out.println("\n--- " + titulo + " ---");
        for (int i = 0; i < lista.size(); i++) {
            System.out.printf("  [%2d] %s%n", i + 1, lista.get(i));
        }
        System.out.println("  [ 0] Cancelar");

        int indice = leitor.lerInteiroNoIntervalo("Selecione o androide pelo número: ", 0, lista.size());
        if (indice == 0) {
            System.out.println("Operação cancelada.");
            return null;
        }
        return lista.get(indice - 1);
    }

    private void executarAtividadeComTempo(Androide androide, String nomeAtividade, Runnable acao) {
        int nivelAntes = androide.getNivel();
        int turnoAntes = oficina.getTurno();
        long ativosAntes = oficina.getFrota().contarAtivos();

        try {
            acao.run();
            System.out.printf("%nAtividade '%s' concluída para %s!%n", nomeAtividade, androide.getNome());

            if (androide.getNivel() > nivelAntes) {
                System.out.printf("Evolução de IA: %s subiu do nível %d para o nível %d e recebeu atualização de firmware!%n",
                        androide.getNome(), nivelAntes, androide.getNivel());
            }

            if (oficina.getTurno() > turnoAntes) {
                System.out.printf("Fim do turno %d! Todos os androides ativos sofreram desgaste natural. Turno atual: %d.%n",
                        turnoAntes, oficina.getTurno());
                long ativosDepois = oficina.getFrota().contarAtivos();
                if (ativosDepois < ativosAntes) {
                    System.out.printf("ATENÇÃO: %d androide(s) foi(ram) desativado(s) após o desgaste ou atividade!%n",
                            ativosAntes - ativosDepois);
                }
            } else if (!androide.isAtivo()) {
                System.out.printf("ATENÇÃO: %s atingiu integridade 0 e foi DESATIVADO!%n", androide.getNome());
            }

            System.out.println("Estado atualizado:");
            androide.informacoes();
            System.out.println();
        } catch (RuntimeException e) {
            System.out.println("\nAtividade não realizada: " + e.getMessage());
        }
    }
}
