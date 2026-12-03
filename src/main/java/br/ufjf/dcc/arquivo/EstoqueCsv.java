package br.ufjf.dcc.arquivo;

import br.ufjf.dcc.almoxarifado.Insumo;

import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Objects;
import java.util.function.Consumer;

public class EstoqueCsv {

    public static final Path CAMINHO_PADRAO = Path.of("dados", "estoque.csv");
    public static final String[] CABECALHO = {"insumo", "quantidade"};

    private record RegistroEstoque(Insumo insumo, int quantidade) {
    }

    private EstoqueCsv() {
    }

    public static EnumMap<Insumo, Integer> carregarIniciais() {
        return ler(CAMINHO_PADRAO);
    }

    public static EnumMap<Insumo, Integer> ler(String caminho) {
        if (caminho == null || caminho.isBlank()) {
            System.out.println("Caminho do arquivo de estoque não informado.");
            return inicializarMapaVazio();
        }
        return ler(Path.of(caminho));
    }

    public static EnumMap<Insumo, Integer> ler(Path caminho) {
        return ler(caminho, System.out::println);
    }

    public static EnumMap<Insumo, Integer> ler(Path caminho, Consumer<String> notificador) {
        EnumMap<Insumo, Integer> estoque = inicializarMapaVazio();
        LeitorCsv.ResultadoLeitura<RegistroEstoque> resultado = LeitorCsv.lerComRelatorio(
                caminho, CABECALHO.length, CABECALHO, EstoqueCsv::converterLinha, notificador);

        for (RegistroEstoque registro : resultado.registros()) {
            estoque.put(registro.insumo(), registro.quantidade());
        }
        return estoque;
    }

    public static Insumo parseInsumo(String valor) {
        if (valor == null || valor.isEmpty()) {
            throw new IllegalArgumentException("insumo vazio.");
        }
        return switch (valor) {
            case "OLEO_SINTETICO" -> Insumo.OLEO_SINTETICO_LEVE;
            case "OLEO_AVIACAO" -> Insumo.OLEO_AVIACAO;
            case "LUBRIFICANTE_GRAFITE" -> Insumo.LUBRIFICANTE_GRAFITE;
            case "OLEO_SILICONE" -> Insumo.OLEO_SILICONE;
            case "GRAXA_LITIO" -> Insumo.GRAXA_LITIO;
            case "GRAXA_ALTA_PRESSAO" -> Insumo.GRAXA_ALTA_PRESSAO;
            case "KIT_MANUTENCAO" -> Insumo.KIT_MANUTENCAO;
            default -> throw new IllegalArgumentException("insumo desconhecido: '" + valor + "'.");
        };
    }

    public static String nomeCsv(Insumo insumo) {
        Objects.requireNonNull(insumo, "Insumo não pode ser nulo.");
        return insumo == Insumo.OLEO_SINTETICO_LEVE ? "OLEO_SINTETICO" : insumo.name();
    }

    private static EnumMap<Insumo, Integer> inicializarMapaVazio() {
        EnumMap<Insumo, Integer> estoque = new EnumMap<>(Insumo.class);
        for (Insumo insumo : Insumo.values()) {
            estoque.put(insumo, 0);
        }
        return estoque;
    }

    private static RegistroEstoque converterLinha(String[] colunas) {
        Insumo insumo = parseInsumo(colunas[0]);
        int quantidade = parseQuantidade(colunas[1]);
        return new RegistroEstoque(insumo, quantidade);
    }

    private static int parseQuantidade(String valor) {
        if (valor == null || valor.isEmpty()) {
            throw new IllegalArgumentException("campo 'quantidade' vazio.");
        }
        int quantidade;
        try {
            quantidade = Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "número mal formatado no campo 'quantidade': '" + valor + "'.");
        }
        if (quantidade < 0) {
            throw new IllegalArgumentException(
                    "quantidade fora dos limites (deve ser >= 0): " + quantidade + ".");
        }
        return quantidade;
    }
}
