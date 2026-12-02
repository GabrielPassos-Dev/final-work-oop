package br.ufjf.dcc.androide;

import br.ufjf.dcc.almoxarifado.Almoxarifado;
import br.ufjf.dcc.almoxarifado.Insumo;
import br.ufjf.dcc.estado.Estado;

import java.util.Objects;

public abstract class Androide {
    protected Modelo modelo;
    protected final String nome;
    protected final int idade;

    protected int nivel, experiencia, bateria, lubrificacao, estabilidade;

    protected boolean ultimaRecarga = false;
    protected boolean ativo = true;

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

    private void levelUp(){
        if(nivel < 99) nivel += 1;
    }

    private void atualizarFirmware(){
        switch (modelo){
            case HOLO -> addEstabilidade(5);
            case SENTINELA -> addLubrificacao(5);
            case NAUTILUS -> { addBateria(3); addEstabilidade(3); }
            default -> addBateria(5); // Titã
        }
    }

    private void disputarCompeticao(){
        if(integridade() <= 40 || bateria < 50 || lubrificacao < 50) {
            System.out.println("Androide não pode disputar competição no momento");
            return;
        }

        switch (modelo) {
            case FALCAO -> {
                addExperiencia(70);
                rmBateria(30);
                rmLubrificacao(20);
                addEstabilidade(10);
            }

            case HOLO -> {
                addExperiencia(55);
                rmBateria(35);
                rmLubrificacao(15);
                addEstabilidade(15);
            }

            case SENTINELA -> {
                addExperiencia(50);
                rmBateria(15);
                rmLubrificacao(15);
                addEstabilidade(5);
            }

            case NAUTILUS -> {
                addExperiencia(60);
                rmBateria(20);
                rmLubrificacao(20);
                addEstabilidade(10);
            }

            // Titâ
            default -> {
                addExperiencia(65);
                rmBateria(20);
                rmLubrificacao(25);
                rmEstabilidade(10);
            }
        };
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

    // Atividades -> ultimaRecarga = false; exceto recarregar

    public void treinarCircuito(){
        if (integridade() <= 40 || bateria < 20 || lubrificacao < 20) {
            System.out.println("Não pode realizar o circuito");
        }

        switch (modelo) {
            case FALCAO -> {
                addExperiencia(45);
                rmBateria(35);
                rmLubrificacao(25);
            }

            case HOLO -> {
                addExperiencia(35);
                rmBateria(25);
                rmLubrificacao(10);
            }

            case SENTINELA -> {
                addExperiencia(25);
                rmBateria(10);
                rmLubrificacao(10);
            }

            case NAUTILUS -> {
                addExperiencia(35);
                rmBateria(15);
                rmLubrificacao(15);
            }

            // Titã
            default -> {
                addExperiencia(40);
                rmBateria(15);
                rmLubrificacao(25);
            }
        }

        ultimaRecarga = false;
    }

    public void mapearSetor(){
        if (integridade() <= 20 || bateria < 15 || lubrificacao < 15) {
            System.out.println("Não pode mapear setor");
        }

        switch (modelo) {
            case FALCAO -> {
                addExperiencia(25);
                rmBateria(15);
                rmLubrificacao(10);
                addEstabilidade(5);
            }

            case HOLO -> {
                addExperiencia(20);
                rmBateria(20);
                rmLubrificacao(5);
                addEstabilidade(10);
            }

            case SENTINELA -> {
                addExperiencia(15);
                rmBateria(5);
                rmLubrificacao(5);
                addEstabilidade(5);
            }

            case NAUTILUS -> {
                addExperiencia(20);
                rmBateria(10);
                rmLubrificacao(10);
                addEstabilidade(5);
            }

            // Titã
            default -> {
                addExperiencia(25);
                rmBateria(10);
                rmLubrificacao(15);
                rmEstabilidade(5);
            }
        }

        ultimaRecarga = false;
    }

    public void lubrificar(Insumo insumo) {
        if(!podeSerlubrificado(insumo)){
            System.out.println("Androide não pode ser lubrificado");
            return;
        }

        var valor = Almoxarifado.getLubrificacaoPorInsumo(insumo);
        addLubrificacao(valor);
        ultimaRecarga = false;
    }

    public void executarDiagnostico(){
        if (integridade() <= 20 || bateria < 50 || lubrificacao < 50) {
            System.out.println("Não pode executar diagnóstico");
        }

        switch (modelo) {
            case FALCAO -> {
                addExperiencia(20);
                rmBateria(10);
                rmLubrificacao(5);
            }

            case HOLO -> {
                addExperiencia(35);
                rmBateria(10);
                rmLubrificacao(5);
            }

            case SENTINELA -> {
                addExperiencia(15);
                rmBateria(5);
                rmLubrificacao(5);
            }

            case NAUTILUS -> {
                addExperiencia(25);
                rmBateria(10);
                rmLubrificacao(5);
            }

            // Titã
            default -> {
                addExperiencia(15);
                rmBateria(5);
                rmLubrificacao(10);
            }
        }

        ultimaRecarga = false;
    }

    private boolean podeSerlubrificado(Insumo insumo) {
        boolean compativel = Almoxarifado.compativel(insumo, modelo);

        if(!compativel) return false;

        if(Almoxarifado.verificaQuantidade(insumo) <= 0) return false;

        return integridade() > 0 && lubrificacao < 90;
    }

    public void recarregar(){
        if(ultimaRecarga){
            System.out.println("Androide precisa realizar uma atividade antes de recarregar novamente");
            return;
        }

        if(!verificarAtividade() || bateria >= 90) {
            System.out.println("Estado atual invalido para carregamento");
            return;
        }

        int valor;
        switch (modelo){
            case FALCAO -> valor = 30;
            case HOLO -> valor = 40;
            case NAUTILUS -> valor = 35;
            default -> valor = 20; // Titã
        }

        bateria += valor;
        if(bateria > 99){
            bateria = 99;
        }

        ultimaRecarga = true;
    }

    //add e rm para alterar atributos em atividades

    private void addLubrificacao(int add) {
        lubrificacao += add;
        if(lubrificacao > 99) lubrificacao = 99;
    }

    private void rmLubrificacao(int rm){
        lubrificacao -= rm + modificador();
        if(lubrificacao < 0) {
            lubrificacao = 0;
            recalcularAtividade();
        }
    }

    private void addExperiencia(int add){
        experiencia += add - modificador();
        if(experiencia > 99) {
            experiencia = 0;
            levelUp();
            atualizarFirmware();
            if (nivel % 15 == 0) disputarCompeticao();
        }
    }

    private void rmExperiencia(int rm){
        experiencia -= rm + modificador();
        if (experiencia < 0) experiencia = 0;
    }

    private void addBateria(int add){
        bateria += add;
        if(bateria > 99) bateria = 99;
    }

    private void rmBateria(int rm){
        bateria -= rm + modificador();
        if (bateria < 0){
            bateria = 0;
            recalcularAtividade();
        }
    }

    private void addEstabilidade(int add){
        estabilidade += add;
        if(estabilidade > 99) estabilidade= 99;
    }

    private void rmEstabilidade(int rm){
        estabilidade -= rm + modificador();
        if (estabilidade < 0){
            estabilidade = 0;
            recalcularAtividade();
        }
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
