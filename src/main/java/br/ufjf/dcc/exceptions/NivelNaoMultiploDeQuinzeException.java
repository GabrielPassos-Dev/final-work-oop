package br.ufjf.dcc.exceptions;

/**
 * Exceção lançada quando um androide tenta competir em nível não múltiplo de 15.
 *
 * @author Lucas Nascimento (202535012)
 */
public class NivelNaoMultiploDeQuinzeException extends RuntimeException {
    public NivelNaoMultiploDeQuinzeException(String message) {
        super(message);
    }
}
