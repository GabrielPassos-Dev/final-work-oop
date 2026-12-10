package br.ufjf.dcc.exceptions;

/**
 * Exceção lançada quando o estado atual do androide impede a operação solicitada.
 *
 * @author Lucas Nascimento (202535012)
 */
public class EstadoAtualInvalidoException extends RuntimeException {
    public EstadoAtualInvalidoException(String message) {
        super(message);
    }
}
