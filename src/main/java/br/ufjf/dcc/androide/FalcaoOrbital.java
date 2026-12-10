package br.ufjf.dcc.androide;

import br.ufjf.dcc.exceptions.HabilidadeIndisponivelException;
import br.ufjf.dcc.habilidade.Autodidata;

/**
 * Modelo Falcão Orbital: versão espacial de Falcão com aprendizado por reforço.
 *
 * @author Gabriel Passos (202535024)
 * @author Daniel Behrensdorf (202535003)
 */
public class FalcaoOrbital extends Falcao implements Autodidata {
    private static final int XP_APRENDIZADO = 40;
    private static final int TAMANHO_FAIXA = 10;

    private int ultimaFaixaDeAprendizado = -1;

    FalcaoOrbital(String nome, int idade, int nivel, int experiencia,
                  int bateria, int lubrificacao, int estabilidade) {
        super(Modelo.FALCAO_ORBITAL, nome, idade, nivel, experiencia, bateria, lubrificacao, estabilidade);
    }

    @Override
    public void aprenderPorReforco() {
        int faixaAtual = getNivel() / TAMANHO_FAIXA;
        if (faixaAtual == ultimaFaixaDeAprendizado) {
            throw new HabilidadeIndisponivelException(String.format(
                    "%s já aprendeu por reforço na faixa de níveis %d-%d.",
                    getNome(), faixaAtual * TAMANHO_FAIXA, faixaAtual * TAMANHO_FAIXA + 9));
        }

        aplicarHabilidade("aprender por reforço", new Efeito(XP_APRENDIZADO, 0, 0, 0));
        ultimaFaixaDeAprendizado = faixaAtual;
    }
}
