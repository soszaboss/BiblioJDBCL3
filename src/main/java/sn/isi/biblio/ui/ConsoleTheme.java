package sn.isi.biblio.ui;

import java.util.regex.Pattern;

/**
 * Thème visuel console aéré : cadres Unicode arrondis, couleurs ANSI sémantiques,
 * barres de progression ASCII et encadrés de feedback lisibles.
 */
public final class ConsoleTheme {

    public static final int WIDTH = 82;

    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    private static final String PRIMARY = "\u001B[36m";      // Cyan
    private static final String SUCCESS = "\u001B[32m";      // Vert
    private static final String WARNING = "\u001B[33m";      // Jaune
    private static final String ERROR = "\u001B[31m";        // Rouge
    private static final String MUTED = "\u001B[90m";        // Gris

    private static final Pattern ANSI_PATTERN = Pattern.compile("\u001B\\[[;\\d]*m");

    private static boolean ansiEnabled = !"true".equalsIgnoreCase(System.getenv("NO_COLOR"));

    private ConsoleTheme() {
    }

    public static void setAnsiEnabled(boolean enabled) {
        ansiEnabled = enabled;
    }

    public static boolean isAnsiEnabled() {
        return ansiEnabled;
    }

    public static String primary(String text) {
        return wrap(BOLD + PRIMARY, text);
    }

    public static String success(String text) {
        return wrap(SUCCESS, text);
    }

    public static String warning(String text) {
        return wrap(WARNING, text);
    }

    public static String error(String text) {
        return wrap(BOLD + ERROR, text);
    }

    public static String muted(String text) {
        return wrap(MUTED, text);
    }

    public static String bold(String text) {
        return wrap(BOLD, text);
    }

    private static String wrap(String code, String text) {
        if (!ansiEnabled || text == null) {
            return text == null ? "" : text;
        }
        return code + text + RESET;
    }

    public static int visibleLength(String text) {
        if (text == null) {
            return 0;
        }
        return ANSI_PATTERN.matcher(text).replaceAll("").length();
    }

    public static String truncate(String text, int maxLen) {
        if (text == null) {
            return "";
        }
        if (text.length() <= maxLen) {
            return text;
        }
        if (maxLen <= 1) {
            return text.substring(0, Math.max(0, maxLen));
        }
        return text.substring(0, maxLen - 1) + "…";
    }

    public static String padRight(String text, int targetWidth) {
        int len = visibleLength(text);
        if (len >= targetWidth) {
            return text;
        }
        return text + " ".repeat(targetWidth - len);
    }

    public static void printHeader(String title, String rightInfo) {
        System.out.println();
        String top = "╭" + "─".repeat(WIDTH - 2) + "╮";
        String bottom = "╰" + "─".repeat(WIDTH - 2) + "╯";

        int inner = WIDTH - 6;
        String leftStyled = primary(title);
        String rightStyled = muted(rightInfo != null ? rightInfo : "");
        int gap = Math.max(2, inner - visibleLength(leftStyled) - visibleLength(rightStyled));

        System.out.println(muted(top));
        System.out.println(muted("│") + "  " + leftStyled + " ".repeat(gap) + rightStyled + "  " + muted("│"));
        System.out.println(muted(bottom));
        System.out.println();
    }

    public static void printBanner(String dbLabel) {
        System.out.println();
        String top = "╭" + "─".repeat(WIDTH - 2) + "╮";
        String bottom = "╰" + "─".repeat(WIDTH - 2) + "╯";

        String line1Left = primary("◈  B I B L I O   J D B C   L 3");
        String line1Right = muted("Bibliothèque Universitaire");
        int gap1 = Math.max(2, (WIDTH - 6) - visibleLength(line1Left) - visibleLength(line1Right));

        String line2 = muted("Gestion du fonds documentaire & emprunts  •  " + dbLabel + "  •  JDBC Pur");
        int pad2 = Math.max(0, (WIDTH - 6) - visibleLength(line2));

        System.out.println(muted(top));
        System.out.println(muted("│") + "  " + line1Left + " ".repeat(gap1) + line1Right + "  " + muted("│"));
        System.out.println(muted("│") + "  " + line2 + " ".repeat(pad2) + "  " + muted("│"));
        System.out.println(muted(bottom));
        System.out.println();
    }

    public static void printSectionTitle(String title) {
        System.out.println("  " + muted(title.toUpperCase()));
    }

    public static void printSuccessBox(String title, String... lines) {
        printCallout("✔ " + title, SUCCESS, lines);
    }

    public static void printErrorBox(String title, String... lines) {
        printCallout("✖ " + title, ERROR, lines);
    }

    public static void printInfoBox(String title, String... lines) {
        printCallout(title, MUTED, lines);
    }

    private static void printCallout(String title, String color, String... lines) {
        int boxWidth = WIDTH - 4;
        String titlePart = "─ " + title + " ";
        int rem = Math.max(2, boxWidth - 2 - titlePart.length());
        System.out.println();
        System.out.println("  " + wrap(color, "╭" + titlePart + "─".repeat(rem) + "╮"));
        for (String line : lines) {
            int pad = Math.max(0, (boxWidth - 6) - visibleLength(line));
            System.out.println("  " + wrap(color, "│") + "  " + line + " ".repeat(pad) + "  " + wrap(color, "│"));
        }
        System.out.println("  " + wrap(color, "╰" + "─".repeat(boxWidth - 2) + "╯"));
        System.out.println();
    }

    public static String progressBar(int value, int max, int barWidth) {
        int filled = max <= 0 ? 0 : (int) Math.round(((double) value / max) * barWidth);
        filled = Math.max(0, Math.min(barWidth, filled));
        return primary("█".repeat(filled)) + muted("░".repeat(barWidth - filled));
    }

    public static String stockBadge(int available, int total) {
        String ratio = available + "/" + total;
        if (available <= 0) {
            return error("○ " + ratio);
        }
        if (available == 1) {
            return warning("◐ " + ratio);
        }
        return success("● " + ratio);
    }
}
