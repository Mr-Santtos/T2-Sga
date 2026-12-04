package sga;

import java.util.NoSuchElementException;

import sga.view.MenuConsole;

/** Ponto de entrada: abre o menu de console do SGA. */
public class Main {

    public static void main(String[] args) {
        try {
            new MenuConsole().iniciar();
        } catch (NoSuchElementException e) {
            // entrada do teclado encerrada (Ctrl+D / Ctrl+Z): sai sem stack trace
            System.out.println("\nEntrada encerrada. Até logo!");
        }
    }
}
