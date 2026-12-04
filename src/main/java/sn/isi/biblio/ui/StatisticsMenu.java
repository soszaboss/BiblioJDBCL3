package sn.isi.biblio.ui;

import sn.isi.biblio.model.stats.BookStat;
import sn.isi.biblio.model.stats.CategoryStat;
import sn.isi.biblio.model.stats.OccupancyStat;
import sn.isi.biblio.model.stats.StudentStat;
import sn.isi.biblio.service.StatisticsService;

import java.util.List;

public class StatisticsMenu {

    private final InputHelper input;
    private final StatisticsService statisticsService;

    public StatisticsMenu(InputHelper input, StatisticsService statisticsService) {
        this.input = input;
        this.statisticsService = statisticsService;
    }

    public void show() {
        boolean back = false;
        while (!back) {
            ConsoleTheme.printHeader("MODULE 6 — STATISTIQUES (100% SQL)", "GROUP BY • COUNT • JOIN");

            renderOccupancy();
            renderTopBooks();
            renderLoansByCategory();
            renderTopStudents();

            System.out.println("  " + ConsoleTheme.primary("[R]") + " Rafraîchir   " + ConsoleTheme.muted("[0] Retour au menu principal"));
            System.out.println();

            String choice = input.readLine("Action [R, 0]").toUpperCase();
            if ("0".equals(choice)) {
                back = true;
            }
        }
    }

    private void renderOccupancy() {
        OccupancyStat occ = statisticsService.getOccupancyStat();
        ConsoleTheme.printSectionTitle("Taux d'occupation du fonds");
        String bar = ConsoleTheme.progressBar(occ.borrowedCopies(), Math.max(1, occ.totalCopies()), 40);
        System.out.printf("  %s  %s  %s%n%n",
                bar,
                ConsoleTheme.bold(String.format("%.1f%%", occ.occupancyRate())),
                ConsoleTheme.muted("(" + occ.borrowedCopies() + " emprunté(s) / " + occ.totalCopies() + " exemplaires)"));
    }

    private void renderTopBooks() {
        List<BookStat> topBooks = statisticsService.getTop5MostBorrowedBooks();
        ConsoleTheme.printSectionTitle("Top 5 des livres les plus empruntés");
        int maxLoans = topBooks.stream().mapToInt(BookStat::loanCount).max().orElse(1);
        TableRenderer table = new TableRenderer("#", "LIVRE", "AUTEUR", "EMPRUNTS", "VOLUME");
        int rank = 1;
        for (BookStat stat : topBooks) {
            table.addRow(
                    ConsoleTheme.bold(rank++ + "."),
                    ConsoleTheme.truncate(stat.title(), 26),
                    ConsoleTheme.truncate(stat.authorFullName(), 18),
                    ConsoleTheme.primary(String.valueOf(stat.loanCount())),
                    ConsoleTheme.progressBar(stat.loanCount(), maxLoans, 14)
            );
        }
        table.print();
        System.out.println();
    }

    private void renderLoansByCategory() {
        List<CategoryStat> catStats = statisticsService.getLoanCountByCategory();
        ConsoleTheme.printSectionTitle("Nombre d'emprunts par catégorie");
        int maxLoans = catStats.stream().mapToInt(CategoryStat::loanCount).max().orElse(1);
        TableRenderer table = new TableRenderer("CATÉGORIE", "EMPRUNTS", "RÉPARTITION");
        for (CategoryStat stat : catStats) {
            table.addRow(
                    ConsoleTheme.truncate(stat.label(), 28),
                    ConsoleTheme.primary(String.format("%3d", stat.loanCount())),
                    ConsoleTheme.progressBar(stat.loanCount(), maxLoans, 24)
            );
        }
        table.print();
        System.out.println();
    }

    private void renderTopStudents() {
        List<StudentStat> topStudents = statisticsService.getTop5MostActiveStudents();
        ConsoleTheme.printSectionTitle("Top 5 des étudiants les plus actifs");
        TableRenderer table = new TableRenderer("#", "MATRICULE", "ÉTUDIANT", "NIV", "EMPRUNTS");
        int rank = 1;
        for (StudentStat stat : topStudents) {
            table.addRow(
                    ConsoleTheme.bold(rank++ + "."),
                    ConsoleTheme.bold(stat.studentNumber()),
                    ConsoleTheme.truncate(stat.fullName(), 24),
                    ConsoleTheme.primary(stat.level()),
                    ConsoleTheme.bold(stat.loanCount() + " prêt(s)")
            );
        }
        table.print();
        System.out.println();
    }
}
