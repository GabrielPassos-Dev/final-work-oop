package br.ufjf.dcc.exceptions;

/**
 * Exceção lançada quando uma habilidade especial não está disponível para uso no momento.
 *
 * @author Lucas Nascimento (202535012)
 */
public class HabilidadeIndisponivelException extends RuntimeException {
    public HabilidadeIndisponivelException(String message) {
        super(message);
    }
}
