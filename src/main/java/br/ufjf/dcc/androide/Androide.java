package br.ufjf.dcc.androide;

import br.ufjf.dcc.almoxarifado.Almoxarifado;
import br.ufjf.dcc.almoxarifado.Insumo;
import br.ufjf.dcc.estado.Estado;
import br.ufjf.dcc.exceptions.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public abstract class Androide {
    public static final int VALOR_MAXIMO = 99;
    public static final int VALOR_INICIAL = 80;
    public static final int XP_POR_NIVEL = 100;
    public static final int LIMITE_RECARGA_E_LUBRIFICACAO = 90;
    public static final int NIVEIS_POR_COMPETICAO = 15;

    protected record Efeito(int experiencia, int bateria, int lubrificacao, int estabilidade) {}

    protected Modelo modelo;
    private final String nome;
    private final int idade;
    private int nivel, experiencia, bateria, lubrificacao, estabilidade;

    private boolean ultimaAcaoFoiRecarga = false;
    private final Set<Integer> niveisCompetidos = new HashSet<>();

    protected Androide(
            Modelo modelo, String nome, int idade, int nivel, int experiencia,
            int bateria, int lubrificacao, int estabilidade
    ) {
        this.modelo = Objects.requireNonNull(modelo, "Modelo não pode ser nulo");
        this.nome = validarNome(nome);
        this.idade = validarIdade(idade);
        this.nivel = validarFaixa("nivel", nivel);
        this.experiencia = validarFaixa("experiencia", experiencia);
        this.bateria = validarFaixa("bateria", bateria);
        this.lubrificacao = validarFaixa("lubrificacao", lubrificacao);
        this.estabilidade = validarFaixa("estabilidade", estabilidade);
    }

    // ==================================== Fábricas Estaticas ====================================
    public static Androide criar(Modelo modelo, String nome, int idade) {
        return criar(
                modelo, nome, idade, 0, 0, VALOR_INICIAL, VALOR_INICIAL, VALOR_INICIAL
        );
    }

    public static Androide criar(
            Modelo modelo, String nome, int idade, int nivel, int experiencia,
            int bateria, int lubrificacao, int estabilidade
    ) {
        if (modelo == null) {
            throw new IllegalArgumentException("Modelo não pode ser nulo.");
        }
        return switch (modelo) {
            case FALCAO -> new Falcao(
                    nome, idade, nivel, experiencia, bateria, lubrificacao, estabilidade
            );
            case FALCAO_ORBITAL -> new FalcaoOrbital(
                    nome, idade, nivel, experiencia, bateria, lubrificacao, estabilidade
            );
            case HOLO -> new Holo(
                    nome, idade, nivel, experiencia, bateria, lubrificacao, estabilidade
            );
            case SENTINELA -> new Sentinela(
                    nome, idade, nivel, experiencia, bateria, lubrificacao, estabilidade
            );
            case NAUTILUS -> new Nautilus(
                    nome, idade, nivel, experiencia, bateria, lubrificacao, estabilidade
            );
            case TITA -> new Tita(
                    nome, idade, nivel, experiencia, bateria, lubrificacao, estabilidade
            );
        };
    }

    // ==================================== Metodos abstratos ====================================

    protected abstract Efeito efeitoTreino();

    protected abstract Efeito efeitoMapeamento();

    protected abstract Efeito efeitoDiagnostico();

    protected abstract Efeito efeitoCompeticao();

    protected abstract Efeito desgastePorTurno();

    protected abstract Efeito beneficioFirmware();

    protected abstract int valorRecarga();

    // ==================================== Atividades ====================================

    public final void treinarCircuito() {
        exigirCondicoes("treinar no circuito", 40, 20, 20);
        aplicarAtividade(efeitoTreino());
    }

    public final void mapearSetor() {
        exigirCondicoes("mapear setor", 20, 15, 15);
        aplicarAtividade(efeitoMapeamento());
    }

    public final void executarDiagnostico() {
        exigirCondicoes("executar diagnóstico", 20, 50, 50);
        aplicarAtividade(efeitoDiagnostico());
    }

    public final void disputarCompeticao() {
        exigirCondicoes(
                "disputar a competição", 40, 50, 50
        );

        if (nivel <= 0 || nivel % NIVEIS_POR_COMPETICAO != 0)
            throw new NivelNaoMultiploDeQuinzeException(
                    String.format("%s está no nibrl %d: só compete em nível multiplo de 15.", nome,
                            nivel));

        if (niveisCompetidos.contains(nivel)) {
            throw new EstadoAtualInvalidoException(
                    nome + "já disputou a competição do nivel " + nivel + ".");
        }

        niveisCompetidos.add(nivel);
        aplicarAtividade(efeitoDiagnostico());
    }

    public final void recarregar() {
        exigirAtivo("recarregar");

        if (ultimaAcaoFoiRecarga) {
            throw new UltimaRecargaException(nome +
                    " acabou de recarregar: faça outra atividade antes de recarregar de novo.");
        }

        if (bateria >= LIMITE_RECARGA_E_LUBRIFICACAO) {
            throw new EstadoAtualInvalidoException(
                    String.format("%s está com a bateria em %d: só recarrega abaixo de 90.",
                            nome, bateria));
        }

        bateria = limitar(bateria + valorRecarga());
        ultimaAcaoFoiRecarga = true;
    }

    public final void lubrificar(Insumo insumo) {
        if (insumo == null) {
            throw new IllegalArgumentException("isumo nao pode ser nulo");
        }

        exigirAtivo("ser lubrificado");

        if (lubrificacao >= LIMITE_RECARGA_E_LUBRIFICACAO) {
            throw new NaoPodeSerLubrificadoException(
                    String.format("%s está com lubrificação em %d: só lubrifica abaixo de 90.",
                            nome, lubrificacao));
        }

        if(Almoxarifado.verificaQuantidade(insumo) <= 0){
            throw new NaoPodeSerLubrificadoException(
                    "Não há insumos suficientes no estoque"
            );
        }

        if (!Almoxarifado.compativel(insumo, modelo)) {
            throw new NaoPodeSerLubrificadoException(
                    insumo + " não é compativel com o modelo " + modelo + ".");
        }

        lubrificacao = limitar(lubrificacao + Almoxarifado.getLubrificacaoPorInsumo(insumo));
        ultimaAcaoFoiRecarga = false;
    }

    public final void sofrerDesgaste() {
        if (isAtivo()) {
            aplicarSemModificador(desgastePorTurno());
        }
    }

    protected final void aplicarHabilidade(String habilidade, Efeito efeito) {
        exigirAtivo(habilidade);
        aplicarSemModificador(efeito);
        ultimaAcaoFoiRecarga = false;
    }

    // ==================================== Regras internas ====================================

    private void exigirAtivo(String acao) {
        if (!isAtivo())
            throw new IntegridadeBaixaException(nome + " está desativada e não pode " + acao + ".");
    }

    private void exigirCondicoes(
            String acao, int integridadeMaiorQue, int bateriaMinima, int lubrificacaoMinima
    ) {
        exigirAtivo(acao);

        if (getIntegridade() <= integridadeMaiorQue) {
            throw new IntegridadeBaixaException(
                    String.format("%s não pode %s: integridade %d (precisa ser maior que %d)", nome,
                            acao, getIntegridade(), integridadeMaiorQue));
        }

        if (bateria < bateriaMinima) {
            throw new BateriaBaixaException(
                    String.format("%s não pode %s: bateria %d (precisa ser pelo menso %d", nome,
                            acao, bateria, bateriaMinima));
        }

        if (lubrificacao < lubrificacaoMinima) {
            throw new LubrificacaoBaixaException(
                    String.format("%s não pode %s: lubrificação %d (precisa ser pelo menso %d",
                            nome,
                            acao, lubrificacao, lubrificacaoMinima));
        }
    }

    private void aplicarAtividade(Efeito efeito) {
        int modificador = getModificador();

        bateria = variar(bateria, efeito.bateria(), modificador);
        lubrificacao = variar(lubrificacao, efeito.lubrificacao(), modificador);
        estabilidade = variar(estabilidade, efeito.estabilidade(), modificador);

        if (efeito.experiencia() > 0) {
            ganharExperiencia(Math.max(0, efeito.experiencia() - modificador));
        }

        ultimaAcaoFoiRecarga = false;
    }

    private void aplicarSemModificador(Efeito efeito) {
        bateria = limitar(bateria + efeito.bateria());
        lubrificacao = limitar(lubrificacao + efeito.lubrificacao());
        estabilidade = limitar(estabilidade + efeito.estabilidade());

        if (efeito.experiencia() > 0) {
            ganharExperiencia(efeito.experiencia());
        }
    }

    private static int variar(int atual, int delta, int modificador) {
        int ajuste = delta < 0 ? delta - modificador : delta;
        return limitar(atual + ajuste);
    }

    private static int limitar(int val) {
        return Math.clamp(val, 0, VALOR_MAXIMO);
    }

    private void ganharExperiencia(int quantidade) {
        experiencia += quantidade;
        while (experiencia >= XP_POR_NIVEL && nivel < VALOR_MAXIMO) {
            experiencia -= XP_POR_NIVEL;
            nivel++;
            atualizarFirmware();
        }

        if (nivel == VALOR_MAXIMO) {
            experiencia = limitar(experiencia);
        }
    }

    private void atualizarFirmware() {
        if (isAtivo()) {
            aplicarSemModificador(beneficioFirmware());
        }
    }

    private static String validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("nome não pode ser vazio");
        }

        if (nome.contains(".")) {
            throw new IllegalArgumentException("nome não pode conter '.'");
        }

        return nome.strip();
    }

    private static int validarIdade(int idade){
        if (idade < 0) {
            throw new IllegalArgumentException("Idade não pode ser negativa: " + idade);
        }

        return idade;
    }

    private static int validarFaixa(String campo, int valor) {
        if (valor < 0 || valor > VALOR_MAXIMO) {
            throw new IllegalArgumentException(campo + " fora do limite 0-99: " + valor);
        }

        return valor;
    }

    // ==================================== Consultas ====================================

    public int getIntegridade() {
        return bateria == 0 || lubrificacao == 0 || estabilidade == 0 ? 0
                : (bateria + lubrificacao + estabilidade) / 3;
    }

    public boolean isAtivo() {
        return getIntegridade() > 0;
    }

    protected int getModificador() {
        return nivel / 10;
    }

    public Modelo getModelo() {
        return modelo;
    }

    public String getNome() {
        return nome;
    }

    public int getIdade() {
        return idade;
    }

    public int getNivel() {
        return nivel;
    }

    public int getExperiencia() {
        return experiencia;
    }

    public int getBateria() {
        return bateria;
    }

    public int getLubrificacao() {
        return lubrificacao;
    }

    public int getEstabilidade() {
        return estabilidade;
    }

    // ==================================== Exibição ====================================

    public void informacoes() {
        System.out.printf(
                "%s | %s | Idade: %d | Nível: %d | XP: %d \n" +
                        "Bateria: %d | Lubrificação: %d | Estabilidade: %d | Integridade: %d",
                modelo, nome, idade, nivel, experiencia, bateria, lubrificacao, estabilidade,
                getIntegridade()
        );
    }

    public void estadoAtual() {
        System.out.println(
                "Integridade: " + (
                        getIntegridade() > 70 ? Estado.OPERACIONAL
                                : getIntegridade() >= 40 ? Estado.ATENCAO
                                : getIntegridade() > 0 ? Estado.CRITICO
                                : Estado.DESATIVADO
                )
        );
        System.out.println(
                "Bateria: " + (bateria < 50 ? Estado.BATERIA_BAIXA : Estado.CARREGADO)
        );
        System.out.println(
                "Lubrificação: " + (lubrificacao < 50 ? Estado.RESSECADO : Estado.LUBRIFICADO)
        );
        System.out.println(
                "Estabilidade: " + (estabilidade < 50 ? Estado.INSTAVEL : Estado.ESTAVEL)
        );
    }

    @Override
    public String toString() {
        return String.format("%-10s %-15s nível %2d  integridade %2d%s",
                nome, modelo, nivel, getIntegridade(), isAtivo() ? "" : "  [DESATIVADO]");
    }

    // ==================================== Igualdade ====================================

    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) return true;
        if (!(objeto instanceof Androide outro)) return false;
        return modelo == outro.modelo
                && nome.equals(outro.nome)
                && idade == outro.idade
                && nivel == outro.nivel
                && experiencia == outro.experiencia
                && bateria == outro.bateria
                && lubrificacao == outro.lubrificacao
                && estabilidade == outro.estabilidade;
    }

    @Override
    public int hashCode() {
        return Objects.hash(modelo, nome, idade, nivel, experiencia, bateria, lubrificacao,
                estabilidade);
    }
}
