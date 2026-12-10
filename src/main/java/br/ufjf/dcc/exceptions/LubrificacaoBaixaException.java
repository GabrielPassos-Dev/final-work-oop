package br.ufjf.dcc.exceptions;

/**
 * Exceção lançada quando a lubrificação do androide é insuficiente para a atividade.
 *
 * @author Lucas Nascimento (202535012)
 */
public class LubrificacaoBaixaException extends RuntimeException {
    public LubrificacaoBaixaException(String message) {
        super(message);
    }
}
