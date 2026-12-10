package br.ufjf.dcc.exceptions;

/**
 * Exceção lançada quando um androide desativado tenta executar uma atividade.
 *
 * @author Lucas Nascimento (202535012)
 */
public class AndroideInativoException extends RuntimeException {
    public AndroideInativoException(String message) {
        super(message);
    }
}
