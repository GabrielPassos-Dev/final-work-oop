package br.ufjf.dcc.exceptions;

/**
 * Exceção lançada quando o androide não pode ser lubrificado com o insumo escolhido.
 *
 * @author Lucas Nascimento (202535012)
 */
public class NaoPodeSerLubrificadoException extends RuntimeException {
    public NaoPodeSerLubrificadoException(String message) {
        super(message);
    }
}
