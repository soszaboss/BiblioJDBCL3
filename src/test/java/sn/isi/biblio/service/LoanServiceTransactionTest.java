package sn.isi.biblio.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import sn.isi.biblio.TestDatabaseHelper;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.BookDaoImpl;
import sn.isi.biblio.dao.LoanDaoImpl;
import sn.isi.biblio.dao.StudentDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Loan;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LoanServiceTransactionTest {

    private LoanService loanService;
    private BookService bookService;

    @BeforeEach
    void setUp() throws Exception {
        TestDatabaseHelper.initFreshDatabase();
        this.loanService = new LoanService();
        this.bookService = new BookService();
    }

    @Test
    @DisplayName("Emprunt valide : COMMIT insère le prêt et décrémente available_copies")
    void borrowBook_valid_commitsLoanAndDecrementsStock() {
        // Étudiant #1 (1 prêt actif, 0 retard) emprunte Livre #2 (2 disponibles sur 3)
        int stockBefore = bookService.findById(2).orElseThrow().getAvailableCopies();
        int loansBefore = loanService.findAllLoans().size();

        Loan created = loanService.borrowBook(1, 2);

        assertNotNull(created.getId());
        assertEquals(LocalDate.now(), created.getLoanDate());
        assertEquals(LocalDate.now().plusDays(14), created.getDueDate());
        assertEquals(stockBefore - 1, bookService.findById(2).orElseThrow().getAvailableCopies());
        assertEquals(loansBefore + 1, loanService.findAllLoans().size());
    }

    @Test
    @DisplayName("Règle 1 (Stock = 0) : emprunt refusé, aucun prêt créé et stock inchangé")
    void borrowBook_outOfStock_refusedAndUnchanged() {
        // Livre #5 a available_copies = 0 dans data.sql
        int loansBefore = loanService.findAllLoans().size();

        BusinessRuleException ex = assertThrows(
                BusinessRuleException.class,
                () -> loanService.borrowBook(1, 5)
        );

        assertTrue(ex.getMessage().toLowerCase().contains("exemplaire"));
        assertEquals(0, bookService.findById(5).orElseThrow().getAvailableCopies());
        assertEquals(loansBefore, loanService.findAllLoans().size());
    }

    @Test
    @DisplayName("Règle 2 (3 emprunts en cours) : emprunt refusé, stock et emprunts inchangés")
    void borrowBook_maxActiveLoansReached_refused() {
        // Étudiant #3 possède déjà 3 emprunts en cours dans data.sql
        int stockBefore = bookService.findById(1).orElseThrow().getAvailableCopies();
        int loansBefore = loanService.findAllLoans().size();

        BusinessRuleException ex = assertThrows(
                BusinessRuleException.class,
                () -> loanService.borrowBook(3, 1)
        );

        assertTrue(ex.getMessage().contains("3"));
        assertEquals(stockBefore, bookService.findById(1).orElseThrow().getAvailableCopies());
        assertEquals(loansBefore, loanService.findAllLoans().size());
    }

    @Test
    @DisplayName("Règle 3 (Emprunt en retard) : emprunt refusé, stock et emprunts inchangés")
    void borrowBook_studentHasOverdueLoan_refused() {
        // Étudiant #2 a un emprunt en retard dans data.sql
        int stockBefore = bookService.findById(2).orElseThrow().getAvailableCopies();
        int loansBefore = loanService.findAllLoans().size();

        BusinessRuleException ex = assertThrows(
                BusinessRuleException.class,
                () -> loanService.borrowBook(2, 2)
        );

        assertTrue(ex.getMessage().toLowerCase().contains("retard"));
        assertEquals(stockBefore, bookService.findById(2).orElseThrow().getAvailableCopies());
        assertEquals(loansBefore, loanService.findAllLoans().size());
    }

    @Test
    @DisplayName("Rollback JDBC réel : une erreur SQL après INSERT loan annule l'insertion")
    void borrowBook_sqlErrorDuringDecrement_rollsBackLoanInsert() {
        int loansBefore = loanService.findAllLoans().size();
        int stockBefore = bookService.findById(2).orElseThrow().getAvailableCopies();

        BookDao failingBookDao = new BookDaoImpl() {
            @Override
            public boolean decrementAvailableCopies(Connection cnx, int bookId) throws SQLException {
                throw new SQLException("Panne simulée lors de la mise à jour du stock");
            }
        };

        LoanService serviceWithFailure = new LoanService(new LoanDaoImpl(), failingBookDao, new StudentDaoImpl());

        assertThrows(DaoException.class, () -> serviceWithFailure.borrowBook(1, 2));

        // Preuve du ROLLBACK : l'INSERT dans loan a été annulé et le stock n'a pas bougé
        assertEquals(loansBefore, loanService.findAllLoans().size());
        assertEquals(stockBefore, bookService.findById(2).orElseThrow().getAvailableCopies());
    }

    @Test
    @DisplayName("Retour en retard : calcule 100 FCFA/jour et réincrémente le stock en transaction")
    void returnBook_overdue_calculatesPenaltyAndIncrementsStock() {
        // Emprunt #19 (book_id = 1, due_date = 2026-11-19, actif)
        Book bookBefore = bookService.findById(1).orElseThrow();
        LocalDate returnDate = LocalDate.of(2026, 11, 24); // 5 jours de retard

        Loan returned = loanService.returnBook(19, returnDate);

        assertEquals(returnDate, returned.getReturnDate());
        assertEquals(500, returned.getPenalty());
        assertEquals(bookBefore.getAvailableCopies() + 1, bookService.findById(1).orElseThrow().getAvailableCopies());
    }
}
