package br.ufjf.dcc.androide;

import br.ufjf.dcc.almoxarifado.Almoxarifado;
import br.ufjf.dcc.almoxarifado.Insumo;
import br.ufjf.dcc.estado.Estado;
import br.ufjf.dcc.exceptions.*;

import java.util.Objects;

public abstract class Androide {
    protected Modelo modelo;
    protected final String nome;
    protected final int idade;

    protected int nivel, experiencia, bateria, lubrificacao, estabilidade;

    protected boolean ultimaRecarga = false;
    protected boolean ativo = true;
    protected boolean nivelMultiploDeQuinze = false;

    protected Androide(String nome, int idade) {
        this.nome = nome;
        this.idade = idade;
        this.nivel = 0;
        this.experiencia = 0;
        this.bateria = 80;
        this.lubrificacao = 80;
        this.estabilidade = 80;
    }

    public static Androide criar(Modelo modelo, String nome, int idade) {
        return switch (modelo) {
            case FALCAO -> new Falcao(nome, idade);
            case FALCAO_ORBITAL -> new FalcaoOrbital(nome, idade);
            case HOLO -> new Holo(nome, idade);
            case SENTINELA -> new Sentinela(nome, idade);
            case NAUTILUS -> new Nautilus(nome, idade);
            default -> new Tita(nome, idade);
        };
    }

    protected int integridade() {
        return bateria == 0 || lubrificacao == 0 || estabilidade == 0 ? 0
                : (bateria + lubrificacao + estabilidade) / 3;
    }

    protected void recalcularAtividade() {
        ativo = integridade() > 0;
    }

    protected boolean verificarAtividade() {
        return ativo;
    }

    protected int modificador() {
        return nivel / 10;
    }

    protected void levelUp(){
        if(nivel < 99) nivel += 1;
    }

    // Comportamento

    public void informacoes() {
        System.out.printf(
                "%s | %s | Idade: %d | Nível: %d | XP: %d \n" +
                "Bateria: %d | Lubrificação: %d | Estabilidade: %d | Integridade: %d",
                modelo, nome, idade, nivel, experiencia, bateria, lubrificacao, estabilidade, integridade()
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

    public void lubrificar(Insumo insumo) {
        if(!podeSerLubrificado(insumo)){
            throw new NaoPodeSerLubrificadoException(
                    nome + " não pode ser lubrificado"
            );
        }

        var valor = Almoxarifado.getLubrificacaoPorInsumo(insumo);
        addLubrificacao(valor);
    }

    public void recarregar(){
        if (podeRecarregar()){
            int valor;
            switch (modelo){
                case FALCAO -> valor = 30;
                case HOLO -> valor = 40;
                case NAUTILUS -> valor = 35;
                default -> valor = 20; // Titã e Sentinela
            }

            bateria += valor;
            if(bateria > 99) bateria = 99;

            ultimaRecarga = true;
        }
    }

    protected abstract void atualizarFirmware();

    protected void realizouAtividade() {
        ultimaRecarga = false;
    }

    // Verificações

    private boolean podeSerLubrificado(Insumo insumo) {
        boolean compativel = Almoxarifado.compativel(insumo, modelo);

        if(!compativel) return false;

        if(Almoxarifado.verificaQuantidade(insumo) <= 0) return false;

        return integridade() > 0 && lubrificacao < 90;
    }

    private boolean podeRecarregar(){
        if(ultimaRecarga){
            throw new UltimaRecargaException(
                    nome + " precisa realizar uma atividade antes de recarregar novamente"
            );
        }

        if(!verificarAtividade() || bateria >= 90) {
            throw new EstadoAtualInvalidoException("Estado atual inválido para carregamento");
        }

        return true;
    }

    private void validarCondicoes(String acao, int minIntegridade, int minBateria, int minLubrificacao) {
        if (integridade() <= minIntegridade) {
            throw new IntegridadeBaixaException(nome + " não pode " + acao + " por integridade baixa");
        }
        if (bateria < minBateria) {
            throw new BateriaBaixaException(nome + " não pode " + acao + " por bateria baixa");
        }
        if (lubrificacao < minLubrificacao) {
            throw new LubrificacaoBaixaException(nome + " não pode " + acao + " por lubrificação baixa");
        }
    }

    protected boolean aptoParaCompetir() {
        validarCondicoes("competir", 40, 50, 50);

        if (!nivelMultiploDeQuinze){
            throw new NivelNaoMultiploDeQuinzeException(
                    nome + " não pode competir por não possuir nível multiplo de quinze"
            );
        }

        return true;
    }

    protected boolean aptoParaTreinarCircuito(){
        validarCondicoes("treinar circuito", 40, 20, 20);
        return true;
    }

    protected boolean aptoParaMapearSetor(){
        validarCondicoes("mapear setor", 20, 15, 15);
        return true;
    }

    protected boolean aptoParaExecutarDiagnostico(){
        validarCondicoes("executar diagnostico", 20, 50, 50);
        return true;
    }

    // Atividades -> realizouAtividade();

    public abstract void disputarCompeticao();

    public abstract void treinarCircuito();

    public abstract void mapearSetor();

    public abstract void executarDiagnostico();

    //add e rm para alterar atributos em atividades

    protected void addLubrificacao(int add) {
        lubrificacao += add;
        if(lubrificacao > 99) lubrificacao = 99;
    }

    protected void rmLubrificacao(int rm){
        lubrificacao -= rm + modificador();
        if(lubrificacao < 0) {
            lubrificacao = 0;
            recalcularAtividade();
        }
    }

    protected void addExperiencia(int add){
        experiencia += add - modificador();
        if(experiencia > 99) {
            experiencia = 0;
            levelUp();
            atualizarFirmware();
            if (nivel % 15 == 0) nivelMultiploDeQuinze = true;
        }
    }

    protected void addBateria(int add){
        bateria += add;
        if(bateria > 99) bateria = 99;
    }

    protected void rmBateria(int rm){
        bateria -= rm + modificador();
        if (bateria < 0){
            bateria = 0;
            recalcularAtividade();
        }
    }

    protected void addEstabilidade(int add){
        estabilidade += add;
        if(estabilidade > 99) estabilidade= 99;
    }

    protected void rmEstabilidade(int rm){
        estabilidade -= rm + modificador();
        if (estabilidade < 0){
            estabilidade = 0;
            recalcularAtividade();
        }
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
