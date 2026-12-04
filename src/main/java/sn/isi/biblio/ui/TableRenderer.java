package sn.isi.biblio.ui;

import java.util.ArrayList;
import java.util.List;

/**
 * Moteur de rendu de tableaux console aérés, compatible avec les séquences ANSI.
 */
public class TableRenderer {

    private final String[] headers;
    private final List<String[]> rows = new ArrayList<>();

    public TableRenderer(String... headers) {
        this.headers = headers;
    }

    public void addRow(String... cells) {
        rows.add(cells);
    }

    public void print() {
        int cols = headers.length;
        int[] widths = new int[cols];

        for (int i = 0; i < cols; i++) {
            widths[i] = ConsoleTheme.visibleLength(headers[i]);
        }
        for (String[] row : rows) {
            for (int i = 0; i < Math.min(cols, row.length); i++) {
                widths[i] = Math.max(widths[i], ConsoleTheme.visibleLength(row[i]));
            }
        }

        // En-tête
        StringBuilder headerLine = new StringBuilder("  ");
        StringBuilder separatorLine = new StringBuilder("  ");
        for (int i = 0; i < cols; i++) {
            headerLine.append(ConsoleTheme.muted(ConsoleTheme.padRight(headers[i], widths[i])));
            separatorLine.append(ConsoleTheme.muted("─".repeat(widths[i])));
            if (i < cols - 1) {
                headerLine.append("  ");
                separatorLine.append("  ");
            }
        }
        System.out.println(headerLine);
        System.out.println(separatorLine);

        if (rows.isEmpty()) {
            System.out.println("  " + ConsoleTheme.muted("(Aucun élément à afficher)"));
            return;
        }

        for (String[] row : rows) {
            StringBuilder line = new StringBuilder("  ");
            for (int i = 0; i < cols; i++) {
                String cell = i < row.length && row[i] != null ? row[i] : "";
                line.append(ConsoleTheme.padRight(cell, widths[i]));
                if (i < cols - 1) {
                    line.append("  ");
                }
            }
            System.out.println(line);
        }
    }
}
