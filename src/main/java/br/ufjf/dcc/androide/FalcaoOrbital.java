package br.ufjf.dcc.androide;

import br.ufjf.dcc.exceptions.HabilidadeIndisponivelException;
import br.ufjf.dcc.habilidade.Autodidata;

public class FalcaoOrbital extends Falcao implements Autodidata {
    private static final String ACAO_HABILIDADE = "aprender por reforço";
    private static final int XP_APRENDIZADO = 40;
    private static final int TAMANHO_FAIXA = 10;

    private int ultimaFaixaDeAprendizado = -1;

    FalcaoOrbital(
            String nome, int idade, int nivel, int experiencia,
            int bateria, int lubrificacao, int estabilidade
    ) {
        super(Modelo.FALCAO_ORBITAL, nome, idade, nivel, experiencia, bateria, lubrificacao, estabilidade);
    }

    @Override
    public void aprenderPorReforco() {
        exigirAtivo(ACAO_HABILIDADE);
        int faixaAtual = getNivel() / TAMANHO_FAIXA;

        if (faixaAtual == ultimaFaixaDeAprendizado) {
            throw new HabilidadeIndisponivelException(String.format(
                    "%s já aprendeu por reforço na faixa de níveis %d-%d.",
                    getNome(), faixaAtual * TAMANHO_FAIXA, faixaAtual * TAMANHO_FAIXA + 9));
        }

        aplicarHabilidade(
                ACAO_HABILIDADE,
                new Efeito(XP_APRENDIZADO, 0, 0, 0)
        );

        ultimaFaixaDeAprendizado = faixaAtual;
    }
}