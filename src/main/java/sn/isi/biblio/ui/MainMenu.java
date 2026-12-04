package sn.isi.biblio.ui;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.stats.OccupancyStat;
import sn.isi.biblio.service.AuthorService;
import sn.isi.biblio.service.BookService;
import sn.isi.biblio.service.CategoryService;
import sn.isi.biblio.service.LoanService;
import sn.isi.biblio.service.StatisticsService;
import sn.isi.biblio.service.StudentService;

public class MainMenu {

    private final InputHelper input;
    private final StatisticsService statisticsService;
    private final CategoryMenu categoryMenu;
    private final AuthorMenu authorMenu;
    private final BookMenu bookMenu;
    private final StudentMenu studentMenu;
    private final LoanMenu loanMenu;
    private final StatisticsMenu statisticsMenu;

    public MainMenu(InputHelper input) {
        this.input = input;
        CategoryService categoryService = new CategoryService();
        AuthorService authorService = new AuthorService();
        BookService bookService = new BookService();
        StudentService studentService = new StudentService();
        LoanService loanService = new LoanService();
        this.statisticsService = new StatisticsService();

        this.categoryMenu = new CategoryMenu(input, categoryService);
        this.authorMenu = new AuthorMenu(input, authorService);
        this.bookMenu = new BookMenu(input, bookService, categoryService, authorService);
        this.studentMenu = new StudentMenu(input, studentService);
        this.loanMenu = new LoanMenu(input, loanService, studentService, bookService);
        this.statisticsMenu = new StatisticsMenu(input, statisticsService);
    }

    public void start() {
        boolean running = true;
        while (running) {
            ConsoleTheme.printBanner(DatabaseConnection.getDatabaseLabel());
            renderLiveKpis();

            ConsoleTheme.printSectionTitle("Menu Principal");
            System.out.println();
            System.out.println("    " + ConsoleTheme.primary("[1]") + "  " + ConsoleTheme.bold("Catégories")
                    + "         " + ConsoleTheme.muted("Classement, comptage par catégorie, CRUD"));
            System.out.println("    " + ConsoleTheme.primary("[2]") + "  " + ConsoleTheme.bold("Auteurs")
                    + "            " + ConsoleTheme.muted("Répertoire, recherche partielle, bibliographie"));
            System.out.println("    " + ConsoleTheme.primary("[3]") + "  " + ConsoleTheme.bold("Livres")
                    + "             " + ConsoleTheme.muted("Catalogue paginé, recherche, fiche détaillée"));
            System.out.println("    " + ConsoleTheme.primary("[4]") + "  " + ConsoleTheme.bold("Étudiants")
                    + "          " + ConsoleTheme.muted("Fiches L1–M2, matricule, historique d'emprunts"));
            System.out.println("    " + ConsoleTheme.primary("[5]") + "  " + ConsoleTheme.bold("Emprunts & Retours")
                    + " " + ConsoleTheme.muted("Prêts transactionnels, retards & pénalités"));
            System.out.println("    " + ConsoleTheme.primary("[6]") + "  " + ConsoleTheme.bold("Statistiques SQL")
                    + "   " + ConsoleTheme.muted("Top 5 livres/étudiants, taux d'occupation"));
            System.out.println();
            System.out.println("    " + ConsoleTheme.muted("[0]  Quitter l'application"));
            System.out.println();

            String choice = input.readLine("Votre choix [1-6, 0 pour quitter]");
            try {
                switch (choice) {
                    case "1" -> categoryMenu.show();
                    case "2" -> authorMenu.show();
                    case "3" -> bookMenu.show();
                    case "4" -> studentMenu.show();
                    case "5" -> loanMenu.show();
                    case "6" -> statisticsMenu.show();
                    case "0" -> {
                        System.out.println();
                        System.out.println("  " + ConsoleTheme.primary("◈") + " Merci d'avoir utilisé "
                                + ConsoleTheme.bold("BiblioJDBCL3") + ". À bientôt !");
                        System.out.println();
                        running = false;
                    }
                    default -> ConsoleTheme.printErrorBox("CHOIX INVALIDE", "Veuillez saisir un chiffre entre 0 et 6.");
                }
            } catch (BusinessRuleException ex) {
                ConsoleTheme.printErrorBox("RÈGLE MÉTIER", ex.getMessage());
                input.pause();
            } catch (DaoException ex) {
                ConsoleTheme.printErrorBox("ERREUR BASE DE DONNÉES", ex.getMessage());
                input.pause();
            }
        }
    }

    private void renderLiveKpis() {
        try {
            OccupancyStat occ = statisticsService.getOccupancyStat();
            int activeLoans = statisticsService.countActiveLoans();
            int overdueLoans = statisticsService.countOverdueLoans();

            String c1 = ConsoleTheme.padRight(ConsoleTheme.bold(occ.totalTitles() + " titres"), 16);
            String c2 = ConsoleTheme.padRight(ConsoleTheme.success(occ.availableCopies() + " / " + occ.totalCopies() + " ex."), 16);
            String c3 = ConsoleTheme.padRight(ConsoleTheme.primary(activeLoans + " en cours"), 16);
            String c4Text = overdueLoans > 0
                    ? ConsoleTheme.error(overdueLoans + " alerte(s) !")
                    : ConsoleTheme.success("0 retard");
            String c4 = ConsoleTheme.padRight(c4Text, 16);

            ConsoleTheme.printSectionTitle("Aperçu en direct");
            System.out.println("  " + ConsoleTheme.muted("┌──────────────────┐  ┌──────────────────┐  ┌──────────────────┐  ┌──────────────────┐"));
            System.out.println("  " + ConsoleTheme.muted("│ ") + ConsoleTheme.muted(ConsoleTheme.padRight("Livres", 16))
                    + ConsoleTheme.muted(" │  │ ") + ConsoleTheme.muted(ConsoleTheme.padRight("Disponibles", 16))
                    + ConsoleTheme.muted(" │  │ ") + ConsoleTheme.muted(ConsoleTheme.padRight("Emprunts actifs", 16))
                    + ConsoleTheme.muted(" │  │ ") + ConsoleTheme.muted(ConsoleTheme.padRight("En retard", 16))
                    + ConsoleTheme.muted(" │"));
            System.out.println("  " + ConsoleTheme.muted("│ ") + c1
                    + ConsoleTheme.muted(" │  │ ") + c2
                    + ConsoleTheme.muted(" │  │ ") + c3
                    + ConsoleTheme.muted(" │  │ ") + c4
                    + ConsoleTheme.muted(" │"));
            System.out.println("  " + ConsoleTheme.muted("└──────────────────┘  └──────────────────┘  └──────────────────┘  └──────────────────┘"));
            System.out.println();
        } catch (DaoException ex) {
            System.out.println("  " + ConsoleTheme.warning("⚠ Indicateurs indisponibles : " + ex.getMessage()));
            System.out.println();
        }
    }
}
