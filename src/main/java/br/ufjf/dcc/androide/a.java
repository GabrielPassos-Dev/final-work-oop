package br.ufjf.dcc.androide;

import br.ufjf.dcc.almoxarifado.Almoxarifado;
import br.ufjf.dcc.almoxarifado.Insumo;
import br.ufjf.dcc.estado.Estado;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public abstract class a {
    private final Modelo modelo;
    private final String nome;
    private final int idade;

    private int nivel, experiencia, bateria, lubrificacao, estabilidade;

    private boolean androideAtivo = true;
    private boolean recargaAtiva = false;
    private Set<Integer> niveisCompetidos = new HashSet<>();

    protected Androide(Modelo modelo, String nome, int idade) {
        this.modelo = modelo;
        this.nome = nome;
        this.idade = idade;
        this.nivel = 0;
        this.experiencia = 0;
        this.bateria = 80;
        this.lubrificacao = 80;
        this.estabilidade = 80;
    }

    protected Androide(Modelo modelo, String nome, int idade,
                       int nivel, int experiencia,
                       int bateria, int lubrificacao, int estabilidade) {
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


    // ========================================================
    //                 Experiência e Nível
    // ========================================================

    protected int limitar99(int valor) {
        return Math.max(0, Math.min(99, valor));
    }

    private int getIntegridade() {
        return bateria == 0 || lubrificacao == 0 || estabilidade == 0 ? 0
                : (bateria + lubrificacao + estabilidade) / 3;
    }

    protected void recalcularAtividade() {
        androideAtivo = getIntegridade() > 0;
    }

    public boolean verificarAtividade() {
        recalcularAtividade();
        return androideAtivo;
    }

    protected int getModificador() {
        return nivel / 10;
    }

    protected void subirNivel() {
        if (nivel < 99) nivel++;
    }

    protected void ganharExperiencia(int valor) {
        if (experiencia < 99) {
            experiencia += Math.max(0, valor - getModificador());
        } else {
            experiencia = 0;
            subirNivel();
        }
    }

    private void atualizarFirmware() {
        aplicarBeneficioFirmware();
    }

    protected abstract void aplicarBeneficioFirmware();


    // ========================================================
    //                  Controle do Estado
    // ========================================================

    protected void atualizarBateria(int valor) {
    }

    protected void atualizarLubrificacao(int valor) {
    }

    protected void atualizarEstabilidade(int valor) {
    }


    // ========================================================
    //                      Atividades
    // ========================================================

    protected void validarCondicoes(String acao, int minIntegridade, int minBateria,
                                    int minLubrificacao) {
        if (!verificarAtividade()) {
            throw new IntegridadeBaixaException(nome + " está desativado e não pode " + acao + ".");
        }
        if (getIntegridade() <= minIntegridade) {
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


    protected boolean aptoParaCompetir() {
        validarCondicoes("competir", 40, 50, 50);

        if (nivel <= 0 || nivel % 15 != 0) {
            throw new NivelNaoMultiploDeQuinzeException(
                    nome + " não pode competir no nível " + nivel +
                            " (exige nível múltiplo de 15 maior que 0)."
            );
        }
        if (categoriasCompetidas.contains(nivel)) {
            throw new EstadoAtualInvalidoException(
                    nome + " já disputou a competição do nível " + nivel + "."
            );
        }
        return true;
    }

    protected void registrarCompeticaoAtual() {
        niveisCompetidos.add(nivel);
    }




    public void treinarNoCircuito() {
        if (!verificarAtividade()) {
            System.out.println("Androide: " + this.nome + "inativo, treino cancelado.");
            return;
        }

        if (getIntegridade() <= 40 ||
                bateria < 20 ||
                lubrificacao < 20) {
            System.out.println("Androide: " + this.nome + "fora dos requisitos, treino cancelado.");
            return;
        }

        ganharExperiencia(getExperienciaTreino());
        atualizarBateria(-getCustoBateriaTreino());
        atualizarLubrificacao(-getCustoLubrificacaoTreino());
    }

    protected abstract int getExperienciaTreino();

    protected abstract int getCustoBateriaTreino();

    protected abstract int getCustoLubrificacaoTreino();

    public void mapearSetor() {
    }

    public void executarDiagnostico() {
    }

    public void lubrificar(Insumo insumo) {
    }

    public void recarregar() {
    }

    public void disputarCompeticao() {
    }

    // ========================================================
    //                      Exibição
    // ========================================================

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

    // ========================================================
    //                   Setter e Getters
    // ========================================================

    protected void setLubrificacao(int lubrificacao) {
        this.lubrificacao = lubrificacao;
    }

    protected void setBateria(int val) {

    }

    protected void setExperiencia(int val) {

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

    public boolean isAndroideAtivo() {
        return androideAtivo;
    }

    public boolean isRecargaAtiva() {
        return recargaAtiva;
    }

    public Modelo getModelo() {
        return modelo;
    }

    @Override
    public boolean equals(Object objeto) {
        if (!(objeto instanceof Androide androide)) return false;
        return modelo == androide.modelo
                && nome.equals(androide.nome)
                && idade == androide.idade
                && nivel == androide.nivel
                && experiencia == androide.experiencia
                && bateria == androide.bateria
                && lubrificacao == androide.lubrificacao
                && estabilidade == androide.estabilidade;
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                modelo, nome, idade, nivel, experiencia, bateria, lubrificacao, estabilidade
        );
    }
}
