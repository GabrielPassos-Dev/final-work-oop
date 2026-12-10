package br.ufjf.dcc.ui;

import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Utilitário de leitura segura de entradas de texto e inteiros no terminal.
 *
 * @author Lucas Nascimento (202535012)
 */
public class LeitorTerminal {
    private final Scanner scanner = new Scanner(System.in);

    public String lerLinha(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new NoSuchElementException("Fim da entrada de dados.");
        }
        return scanner.nextLine().trim();
    }

    public String lerTextoNaoVazio(String prompt) {
        while (true) {
            String entrada = lerLinha(prompt);
            if (!entrada.isBlank()) {
                return entrada;
            }
            System.out.println("Entrada vazia. Digite um valor válido.");
        }
    }

    public int lerInteiro(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(lerLinha(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida: digite um número inteiro.");
            }
        }
    }

    public int lerInteiroNoIntervalo(String prompt, int minimo, int maximo) {
        while (true) {
            int valor = lerInteiro(prompt);
            if (valor >= minimo && valor <= maximo) {
                return valor;
            }
            System.out.printf("Opção fora do intervalo (%d a %d). Tente novamente.%n", minimo, maximo);
        }
    }

    public int lerInteiroNaoNegativo(String prompt) {
        while (true) {
            int valor = lerInteiro(prompt);
            if (valor >= 0) {
                return valor;
            }
            System.out.println("O valor não pode ser negativo. Tente novamente.");
        }
    }

    public void aguardarEnter() {
        System.out.print("\nPressione ENTER para continuar...");
        if (scanner.hasNextLine()) {
            scanner.nextLine();
        }
    }
}
