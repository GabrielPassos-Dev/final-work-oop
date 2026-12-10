package br.ufjf.dcc.exceptions;

/**
 * Exceção lançada quando a integridade do androide não atinge o mínimo exigido.
 *
 * @author Lucas Nascimento (202535012)
 */
public class IntegridadeBaixaException extends RuntimeException {
    public IntegridadeBaixaException(String message) {
        super(message);
    }
}
