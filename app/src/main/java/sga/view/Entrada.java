package sga.view;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/** Leitura de dados do teclado com repetição até o usuário digitar um valor válido. */
class Entrada {

    private final Scanner teclado = new Scanner(System.in, StandardCharsets.UTF_8);

    String lerTexto(String rotulo) {
        System.out.print(rotulo + ": ");
        return teclado.nextLine().trim();
    }

    int lerInt(String rotulo) {
        while (true) {
            String texto = lerTexto(rotulo);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("  Digite um número inteiro.");
            }
        }
    }

    /** Aceita vírgula ou ponto; em branco devolve null (nota ainda não lançada). */
    Double lerDecimalOpcional(String rotulo) {
        while (true) {
            String texto = lerTexto(rotulo + " (Enter = em branco)");
            if (texto.isEmpty()) {
                return null;
            }
            try {
                return Double.parseDouble(texto.replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("  Digite um número, por exemplo 7,5.");
            }
        }
    }

    double lerDecimal(String rotulo) {
        while (true) {
            String texto = lerTexto(rotulo);
            try {
                return Double.parseDouble(texto.replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("  Digite um número, por exemplo 7,5.");
            }
        }
    }

    LocalDate lerData(String rotulo) {
        while (true) {
            String texto = lerTexto(rotulo + " (AAAA-MM-DD)");
            try {
                return LocalDate.parse(texto);
            } catch (DateTimeParseException e) {
                System.out.println("  Data inválida. Exemplo: 2005-03-14.");
            }
        }
    }

    void aguardarEnter() {
        System.out.print("\nPressione Enter para continuar...");
        teclado.nextLine();
    }
}
