package br.ufjf.dcc.androide;

import br.ufjf.dcc.almoxarifado.Almoxarifado;
import br.ufjf.dcc.almoxarifado.Insumo;
import br.ufjf.dcc.estado.Estado;
import br.ufjf.dcc.exceptions.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public abstract class Androide {
    protected Modelo modelo;
    private final String nome;
    private final int idade;

    private int nivel, experiencia, bateria, lubrificacao, estabilidade;

    private boolean ultimaRecarga = false;
    private boolean ativo = true;
    private Set<Integer> niveisCompetidos = new HashSet<>();

    protected Androide(String nome, int idade) {
        this.nome = nome;
        this.idade = idade;
        this.nivel = 0;
        this.experiencia = 0;
        this.bateria = 80;
        this.lubrificacao = 80;
        this.estabilidade = 80;
    }

    protected Androide(
            Modelo modelo, String nome, int idade, int nivel, int experiencia,
            int bateria, int lubrificacao, int estabilidade
    ) {
        this.modelo = Objects.requireNonNull(modelo, "Modelo não pode ser nulo");
        this.nome = Objects.requireNonNull(nome, "Nome não pode ser nulo");
        this.idade = idade;
        this.nivel = limitar99(nivel);
        this.experiencia = limitar99(experiencia);
        this.bateria = limitar99(bateria);
        this.lubrificacao = limitar99(lubrificacao);
        this.estabilidade = limitar99(estabilidade);
        recalcularAtividade();
    }

    public static Androide criar(Modelo modelo, String nome, int idade) {
        if (modelo == null) {
            throw new IllegalArgumentException("Modelo não pode ser nulo.");
        }
        return switch (modelo) {
            case FALCAO -> new Falcao(nome, idade);
            case FALCAO_ORBITAL -> new FalcaoOrbital(nome, idade);
            case HOLO -> new Holo(nome, idade);
            case SENTINELA -> new Sentinela(nome, idade);
            case NAUTILUS -> new Nautilus(nome, idade);
            case TITA -> new Tita(nome, idade);
        };
    }

    protected int limitar99(int valor) {
        return Math.clamp(valor, 0, 99);
    }

    private int integridade() {
        return bateria == 0 || lubrificacao == 0 || estabilidade == 0 ? 0
                : (bateria + lubrificacao + estabilidade) / 3;
    }

    private void recalcularAtividade() {
        ativo = integridade() > 0;
    }

    protected int modificador() {
        return nivel / 10;
    }

    protected void subirNivel() {
        if (nivel < 99) nivel += 1;
    }

    // ========================================================
    //                      Exibição
    // ========================================================

    public void informacoes() {
        System.out.printf(
                "%s | %s | Idade: %d | Nível: %d | XP: %d \n" +
                        "Bateria: %d | Lubrificação: %d | Estabilidade: %d | Integridade: %d",
                modelo, nome, idade, nivel, experiencia, bateria, lubrificacao, estabilidade,
                integridade()
        );
    }

    public void estadoAtual() {
        System.out.println(
                "Integridade: " + (
                        integridade() > 70 ? Estado.OPERACIONAL
                                : integridade() >= 40 ? Estado.ATENCAO
                                : integridade() > 0 ? Estado.CRITICO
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

    // ========================================================
    //                  Capacitações
    // ========================================================

    private void validarCondicoes(
            String acao, int minIntegridade, int minBateria, int minLubrificacao
    ) {
        if (!verificarAtividade()) {
            throw new IntegridadeBaixaException(nome + " está desativado e não pode " + acao + ".");
        }
        if (integridade() <= minIntegridade) {
            throw new IntegridadeBaixaException(
                    nome + " não pode " + acao + " por integridade baixa.");
        }
        if (bateria < minBateria) {
            throw new BateriaBaixaException(nome + " não pode " + acao + " por bateria baixa.");
        }
        if (lubrificacao < minLubrificacao) {
            throw new LubrificacaoBaixaException(
                    nome + " não pode " + acao + " por lubrificação baixa.");
        }
    }

    protected boolean aptoParaTreinarCircuito() {
        validarCondicoes("treinar no circuito", 40, 20, 20);
        return true;
    }

    protected boolean aptoParaMapearSetor() {
        validarCondicoes("mapear setor", 20, 15, 15);
        return true;
    }

    protected boolean aptoParaExecutarDiagnostico() {
        validarCondicoes("executar diagnóstico", 20, 50, 50);
        return true;
    }

    public void lubrificar(Insumo insumo) {
        if (!podeSerLubrificado(insumo)) {
            throw new NaoPodeSerLubrificadoException(
                    nome + " não pode ser lubrificado"
            );
        }

        int valor = Almoxarifado.getLubrificacaoPorInsumo(insumo);
        addLubrificacao(valor);
    }

    public void recarregar() {
        if (podeRecarregar()) {
            int valor;
            switch (modelo) {
                case FALCAO -> valor = 30;
                case HOLO -> valor = 40;
                case NAUTILUS -> valor = 35;
                default -> valor = 20; // Titã e Sentinela
            }

            limitar99(bateria += valor);

            ultimaRecarga = true;
        }
    }

    protected boolean aptoParaCompetir() {
        validarCondicoes("competir", 40, 50, 50);

        if (nivel <= 0 || nivel % 15 != 0) {
            throw new NivelNaoMultiploDeQuinzeException(
                    nome + " não pode competir no nível " + nivel +
                            " (exige nível múltiplo de 15 maior que 0)."
            );
        }

        if (niveisCompetidos.contains(nivel)) {
            throw new EstadoAtualInvalidoException(
                    nome + " já disputou a competição do nível " + nivel + "."
            );
        }

        return true;
    }

    private void atualizarFirmware(){
        acaoDeFirmware();
    }

    // ========================================================
    //         Métodos abstratos das Atividades
    // ========================================================

    public abstract void treinarCircuito();

    public abstract void mapearSetor();

    public abstract void executarDiagnostico();

    public abstract void disputarCompeticao();

    protected abstract void acaoDeFirmware();

    // ========================================================
    //            Adds e Rms para Atividades
    // ========================================================

    protected void addLubrificacao(int add) {
        lubrificacao = limitar99(lubrificacao + add);
    }

    protected void rmLubrificacao(int rm) {
        lubrificacao = limitar99(lubrificacao - (rm + modificador()));
        recalcularAtividade();
    }

    protected void addExperiencia(int add) {
        experiencia += add - modificador();
        if (experiencia > 99) {
            experiencia = 0;
            subirNivel();
            atualizarFirmware();
        }
    }

    protected void addBateria(int add) {
        bateria = limitar99(bateria + add);
    }

    protected void rmBateria(int rm) {
        bateria = limitar99(bateria - (rm + modificador()));
        recalcularAtividade();
    }

    protected void addEstabilidade(int add) {
        estabilidade = limitar99(estabilidade + add);
    }

    protected void rmEstabilidade(int rm) {
        estabilidade = limitar99(estabilidade - (rm + modificador()));
        recalcularAtividade();
    }

    protected void realizouAtividade() {
        ultimaRecarga = false;
    }

    // ========================================================
    //                      Verificações
    // ========================================================

    private boolean podeSerLubrificado(Insumo insumo) {
        boolean compativel = Almoxarifado.compativel(insumo, modelo);

        if (!compativel) return false;

        if (Almoxarifado.verificaQuantidade(insumo) <= 0) return false;

        return integridade() > 0 && lubrificacao < 90;
    }

    private boolean podeRecarregar() {
        if (ultimaRecarga) {
            throw new UltimaRecargaException(
                    nome + " precisa realizar uma atividade antes de recarregar novamente"
            );
        }

        if (!verificarAtividade() || bateria >= 90) {
            throw new EstadoAtualInvalidoException("Estado atual inválido para carregamento");
        }

        return true;
    }

    public boolean verificarAtividade() {
        recalcularAtividade();
        return ativo;
    }

    // ========================================================
    //                  Getters
    // ========================================================

    public String getNome() {
        return nome;
    }

    public Modelo getModelo() {
        return modelo;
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

    public boolean isUltimaRecarga() {
        return ultimaRecarga;
    }

    public Set<Integer> getNiveisCompetidos() {
        return niveisCompetidos;
    }

    public boolean isAtivo() {
        return ativo;
    }

    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) return true;
        if (!(objeto instanceof Androide outro)) return false;
        return idade == outro.idade
                && nivel == outro.nivel
                && experiencia == outro.experiencia
                && bateria == outro.bateria
                && lubrificacao == outro.lubrificacao
                && estabilidade == outro.estabilidade
                && ultimaRecarga == outro.ultimaRecarga
                && ativo == outro.ativo
                && modelo == outro.modelo
                && Objects.equals(nome, outro.nome);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                modelo, nome, idade, nivel, experiencia,
                bateria, lubrificacao, estabilidade, ultimaRecarga, ativo
        );
    }
}
