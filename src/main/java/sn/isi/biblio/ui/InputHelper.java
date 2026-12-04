package sn.isi.biblio.ui;

import java.util.Scanner;
import java.util.Set;

/**
 * Assistant de saisie console sécurisé basé sur Scanner.
 * Empêche les crashs de conversion (InputMismatchException) et gère les valeurs par défaut.
 */
public class InputHelper {

    private static final Set<String> VALID_LEVELS = Set.of("L1", "L2", "L3", "M1", "M2");

    private final Scanner scanner;

    public InputHelper(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readLine(String prompt) {
        System.out.print("  " + ConsoleTheme.primary("❯") + " " + prompt + " : ");
        return scanner.nextLine().trim();
    }

    public String readRequired(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("  " + ConsoleTheme.warning("⚠ Ce champ est obligatoire."));
        }
    }

    public String readWithDefault(String prompt, String currentValue) {
        String shown = currentValue != null ? currentValue : "";
        String value = readLine(prompt + " [" + shown + "]");
        return value.isEmpty() ? currentValue : value;
    }

    public int readInt(String prompt) {
        while (true) {
            String raw = readLine(prompt);
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException ex) {
                System.out.println("  " + ConsoleTheme.warning("⚠ Veuillez saisir un nombre entier valide."));
            }
        }
    }

    public int readIntWithDefault(String prompt, int currentValue) {
        while (true) {
            String raw = readLine(prompt + " [" + currentValue + "]");
            if (raw.isEmpty()) {
                return currentValue;
            }
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException ex) {
                System.out.println("  " + ConsoleTheme.warning("⚠ Veuillez saisir un nombre entier valide."));
            }
        }
    }

    public Integer readOptionalInt(String prompt, Integer currentValue) {
        String hint = currentValue != null ? " [" + currentValue + "]" : " [optionnel]";
        while (true) {
            String raw = readLine(prompt + hint);
            if (raw.isEmpty()) {
                return currentValue;
            }
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException ex) {
                System.out.println("  " + ConsoleTheme.warning("⚠ Veuillez saisir un entier ou laisser vide."));
            }
        }
    }

    public String readLevel(String prompt, String currentValue) {
        String hint = currentValue != null ? " [" + currentValue + "]" : "";
        while (true) {
            String raw = readLine(prompt + " (L1/L2/L3/M1/M2)" + hint);
            if (raw.isEmpty() && currentValue != null) {
                return currentValue;
            }
            String upper = raw.toUpperCase();
            if (VALID_LEVELS.contains(upper)) {
                return upper;
            }
            System.out.println("  " + ConsoleTheme.warning("⚠ Niveau invalide. Valeurs acceptées : L1, L2, L3, M1, M2."));
        }
    }

    public boolean confirm(String prompt) {
        String answer = readLine(prompt + " (o/N)");
        return answer.equalsIgnoreCase("o") || answer.equalsIgnoreCase("oui");
    }

    public void pause() {
        System.out.println();
        System.out.print("  " + ConsoleTheme.muted("Appuyez sur Entrée pour continuer..."));
        scanner.nextLine();
    }
}
