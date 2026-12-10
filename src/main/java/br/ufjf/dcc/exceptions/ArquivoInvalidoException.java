package br.ufjf.dcc.exceptions;

/**
 * Exceção lançada quando o caminho de arquivo informado para importação é inválido.
 *
 * @author Lucas Nascimento (202535012)
 */
public class ArquivoInvalidoException extends RuntimeException {
    public ArquivoInvalidoException(String message) {
        super(message);
    }
}
