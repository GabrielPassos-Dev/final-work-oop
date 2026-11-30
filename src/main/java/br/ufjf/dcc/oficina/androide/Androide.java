package br.ufjf.dcc.oficina.androides;

import br.ufjf.dcc.oficina.almoxarifado.Almoxarifado;
import br.ufjf.dcc.oficina.almoxarifado.Insumo;

import java.util.Objects;

public abstract class Androide {
    protected final Modelo modelo;
    protected final String nome;
    protected final int idade;

    protected int nivel, experiencia, bateria, lubrificacao, estabilidade;

    protected boolean ultimaRecarga = false;
    protected boolean ativo = true;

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

    protected int integridade() {
        return bateria == 0 || lubrificacao == 0 || estabilidade == 0 ? 0
                : (bateria + lubrificacao + estabilidade) / 3;
    }

    protected void recalcularAtividade() {
        ativo = integridade() > 0;
    }

    public boolean verificarAtividade() {
        return ativo;
    }

    public static Androide criar(Modelo modelo, String nome, int idade) {
        switch (modelo) {
            case FALCAO:
                return new Falcao(nome, idade);
            case FALCAO_ORBITAL:
                return new FalcaoOrbital(nome, idade);
            case HOLO:
                return new Holo(nome, idade);
            case SENTINELA:
                return new Sentinela(nome, idade);
            case NAUTILUS:
                return new Nautilus(nome, idade);
            default:
                return new Tita(nome, idade);
        }
    }

    protected int modificador() {
        return nivel / 10;
    }

    // Deve ser sobreescrita por cada modelo de acordo com a compatibilidade individual
    protected abstract boolean insumoCompativel(Insumo insumo);

    protected boolean podeSerlubrificado(Insumo insumo) {
        if(!insumoCompativel(insumo)) return false;

        if(Almoxarifado.verificaQuantidade(insumo) <= 0) return false;

        return integridade() > 0 && lubrificacao < 90;
    }

    public void lubrificar(Insumo insumo) {
        if(!podeSerlubrificado(insumo)){
            System.out.println("Androide não pode ser lubrificado");
            return;
        }

        var valor = Almoxarifado.getLubrificacaoPorInsumo(insumo);
        setLubrificacao(valor);
    }

    protected void recarregar(){
        if(ultimaRecarga){
            System.out.println("Androide precisa realizar uma atividade antes de recarregar novamente");
            return;
        }

        if(!ativo || bateria >= 90) {
            System.out.println("Estado atual invalido para carregamento");
            return;
        }

        int valor;
        switch (modelo){
            case FALCAO -> valor = 30;
            case HOLO -> valor = 40;
            case NAUTILUS -> valor = 35;
            default -> valor = 20;
        }

        if(valor + bateria > 99){
            bateria = 99;
        }

        bateria += valor;
        ultimaRecarga = true;
    }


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

    private void setLubrificacao(int lubrificacao) {
        this.lubrificacao = lubrificacao;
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
