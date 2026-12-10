package br.ufjf.dcc.exceptions;

/**
 * Exceção lançada quando a bateria do androide é insuficiente para a atividade.
 *
 * @author Lucas Nascimento (202535012)
 */
public class BateriaBaixaException extends RuntimeException {
    public BateriaBaixaException(String message) {
        super(message);
    }
}
