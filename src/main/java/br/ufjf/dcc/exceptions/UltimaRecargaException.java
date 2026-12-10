package br.ufjf.dcc.exceptions;

/**
 * Exceção lançada quando o androide tenta recarregar duas vezes seguidas.
 *
 * @author Lucas Nascimento (202535012)
 */
public class UltimaRecargaException extends RuntimeException {
    public UltimaRecargaException(String message) {
        super(message);
    }
}
