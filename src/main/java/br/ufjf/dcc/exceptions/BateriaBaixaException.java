package br.ufjf.dcc.exceptions;

public class BateriaBaixaException extends RuntimeException {
    public BateriaBaixaException(String message) {
        super(message);
    }
}
