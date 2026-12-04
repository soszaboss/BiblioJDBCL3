package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;
import sn.isi.biblio.service.BookService;
import sn.isi.biblio.service.LoanService;
import sn.isi.biblio.service.StudentService;

import java.util.List;

public class LoanMenu {

    private final InputHelper input;
    private final LoanService loanService;
    private final StudentService studentService;
    private final BookService bookService;

    public LoanMenu(InputHelper input, LoanService loanService,
                    StudentService studentService, BookService bookService) {
        this.input = input;
        this.loanService = loanService;
        this.studentService = studentService;
        this.bookService = bookService;
    }

    public void show() {
        boolean back = false;
        while (!back) {
            List<Loan> activeLoans = loanService.findActiveLoans();
            long overdueCount = activeLoans.stream().filter(Loan::isOverdue).count();

            ConsoleTheme.printHeader(
                    "MODULE 5 — EMPRUNTS, RETOURS & TRANSACTIONS",
                    activeLoans.size() + " en cours • " + overdueCount + " en retard"
            );
            renderLoansTable(activeLoans, false);

            System.out.println();
            System.out.println("  " + ConsoleTheme.primary("[1]") + " Nouvel emprunt (Transaction)   "
                    + ConsoleTheme.primary("[2]") + " Enregistrer un retour (Transaction)");
            System.out.println("  " + ConsoleTheme.primary("[3]") + " Lister les emprunts en cours   "
                    + ConsoleTheme.primary("[4]") + " Lister les emprunts en retard   "
                    + ConsoleTheme.muted("[0] Retour"));
            System.out.println();

            String choice = input.readLine("Action [1-4, 0 pour retour]");
            try {
                switch (choice) {
                    case "1" -> borrowBook();
                    case "2" -> returnBook();
                    case "3" -> showActiveLoans();
                    case "4" -> showOverdueLoans();
                    case "0" -> back = true;
                    default -> ConsoleTheme.printErrorBox("CHOIX INVALIDE", "Option non reconnue.");
                }
            } catch (BusinessRuleException ex) {
                ConsoleTheme.printErrorBox("EMPRUNT / RETOUR REFUSÉ (ROLLBACK)", ex.getMessage());
                input.pause();
            } catch (DaoException ex) {
                ConsoleTheme.printErrorBox("ERREUR TRANSACTIONNELLE (ROLLBACK)", ex.getMessage());
                input.pause();
            }
        }
    }

    private void borrowBook() {
        ConsoleTheme.printHeader("NOUVEL EMPRUNT", "Durée : 14 jours • Limite : 3 prêts");

        int studentId = input.readInt("ID de l'étudiant");
        Student student = studentService.findById(studentId)
                .orElseThrow(() -> new BusinessRuleException("Étudiant #" + studentId + " introuvable."));

        int bookId = input.readInt("ID du livre");
        Book book = bookService.findById(bookId)
                .orElseThrow(() -> new BusinessRuleException("Livre #" + bookId + " introuvable."));

        Loan created = loanService.borrowBook(studentId, bookId);
        ConsoleTheme.printSuccessBox(
                "TRANSACTION VALIDÉE (COMMIT)",
                "Emprunt #" + created.getId() + " enregistré pour " + ConsoleTheme.bold(student.getFullName()),
                "Livre : " + ConsoleTheme.bold(book.getTitle()),
                "Emprunt : " + created.getLoanDate() + "  →  Retour prévu : " + ConsoleTheme.bold(String.valueOf(created.getDueDate())),
                "Stock décrémenté atomiquement dans la même transaction JDBC."
        );
        input.pause();
    }

    private void returnBook() {
        ConsoleTheme.printHeader("ENREGISTRER UN RETOUR", "Pénalité : 100 FCFA / jour de retard");
        List<Loan> active = loanService.findActiveLoans();
        renderLoansTable(active, false);
        System.out.println();

        int loanId = input.readInt("ID de l'emprunt à clôturer");
        Loan returned = loanService.returnBook(loanId);

        String penaltyLine = returned.getPenalty() > 0
                ? ConsoleTheme.warning("Pénalité appliquée : " + returned.getPenalty() + " FCFA ("
                        + returned.getOverdueDays() + " jour(s) de retard × 100 FCFA)")
                : ConsoleTheme.success("Aucun retard — Pénalité : 0 FCFA");

        ConsoleTheme.printSuccessBox(
                "RETOUR VALIDÉ (COMMIT)",
                "Emprunt #" + returned.getId() + " clôturé le " + returned.getReturnDate(),
                "Livre : " + ConsoleTheme.bold(returned.getBookTitle()) + " (stock réincrémenté)",
                penaltyLine
        );
        input.pause();
    }

    private void showActiveLoans() {
        List<Loan> active = loanService.findActiveLoans();
        ConsoleTheme.printHeader("EMPRUNTS EN COURS", active.size() + " emprunt(s) actif(s)");
        renderLoansTable(active, false);
        input.pause();
    }

    private void showOverdueLoans() {
        List<Loan> overdue = loanService.findOverdueLoans();
        ConsoleTheme.printHeader("EMPRUNTS EN RETARD", overdue.size() + " alerte(s)");
        renderLoansTable(overdue, true);
        input.pause();
    }

    private void renderLoansTable(List<Loan> loans, boolean overdueOnly) {
        TableRenderer table = overdueOnly
                ? new TableRenderer("ID", "ÉTUDIANT", "LIVRE", "ÉCHÉANCE", "RETARD", "PÉNALITÉ EST.")
                : new TableRenderer("ID", "ÉTUDIANT", "LIVRE", "EMPRUNT", "ÉCHÉANCE", "STATUT");

        for (Loan l : loans) {
            if (overdueOnly) {
                long days = l.getOverdueDays();
                int estPenalty = (int) days * LoanService.DAILY_PENALTY_FCFA;
                table.addRow(
                        ConsoleTheme.bold("#" + l.getId()),
                        ConsoleTheme.truncate(l.getStudentFullName(), 18),
                        ConsoleTheme.truncate(l.getBookTitle(), 24),
                        String.valueOf(l.getDueDate()),
                        ConsoleTheme.error("+" + days + " jour(s)"),
                        ConsoleTheme.warning(estPenalty + " FCFA")
                );
            } else {
                String status = l.isOverdue()
                        ? ConsoleTheme.error("RETARD (+" + l.getOverdueDays() + "j)")
                        : ConsoleTheme.success("À JOUR");
                table.addRow(
                        ConsoleTheme.bold("#" + l.getId()),
                        ConsoleTheme.truncate(l.getStudentFullName(), 18),
                        ConsoleTheme.truncate(l.getBookTitle(), 24),
                        String.valueOf(l.getLoanDate()),
                        String.valueOf(l.getDueDate()),
                        status
                );
            }
        }
        table.print();
    }
}
