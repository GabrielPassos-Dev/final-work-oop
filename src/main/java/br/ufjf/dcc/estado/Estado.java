package br.ufjf.dcc.estado;

/**
 * Enumerador dos estados operacionais dos atributos dos androides.
 *
 * @author Lucas Nascimento (202535012)
 */
public enum Estado {
    OPERACIONAL("Operacional"),
    ATENCAO("Atenção"),
    CRITICO("Crítico"),
    DESATIVADO("Desativado"),
    BATERIA_BAIXA("Bateria Baixa"),
    CARREGADO("Carregado"),
    RESSECADO("Ressecado"),
    LUBRIFICADO("Lubrificado"),
    INSTAVEL("Instável"),
    ESTAVEL("Estável");

    private static final int LIMITE = 50;
    private final String descricao;

    Estado(String descricao) {
        this.descricao = descricao;
    }

    public static Estado daIntegridade(int integridade) {
        if (integridade > 70) return OPERACIONAL;
        if (integridade >= 40) return ATENCAO;
        if (integridade > 0) return CRITICO;
        return DESATIVADO;
    }

    public static Estado daBateria(int bateria)           { return bateria < LIMITE ? BATERIA_BAIXA : CARREGADO; }
    public static Estado daLubrificacao(int lubrificacao) { return lubrificacao < LIMITE ? RESSECADO : LUBRIFICADO; }
    public static Estado daEstabilidade(int estabilidade) { return estabilidade < LIMITE ? INSTAVEL : ESTAVEL; }

    @Override
    public String toString() {
        return descricao;
    }
}
