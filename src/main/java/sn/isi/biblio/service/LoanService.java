package sn.isi.biblio.service;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.BookDaoImpl;
import sn.isi.biblio.dao.LoanDao;
import sn.isi.biblio.dao.LoanDaoImpl;
import sn.isi.biblio.dao.StudentDao;
import sn.isi.biblio.dao.StudentDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Service métier des emprunts et retours avec gestion explicite des transactions JDBC
 * (setAutoCommit(false), commit(), rollback()).
 */
public class LoanService {

    public static final int MAX_ACTIVE_LOANS = 3;
    public static final int LOAN_DURATION_DAYS = 14;
    public static final int DAILY_PENALTY_FCFA = 100;

    private final LoanDao loanDao;
    private final BookDao bookDao;
    private final StudentDao studentDao;

    public LoanService() {
        this(new LoanDaoImpl(), new BookDaoImpl(), new StudentDaoImpl());
    }

    public LoanService(LoanDao loanDao, BookDao bookDao, StudentDao studentDao) {
        this.loanDao = loanDao;
        this.bookDao = bookDao;
        this.studentDao = studentDao;
    }

    /**
     * Enregistre un emprunt et décrémente le stock disponible dans une seule transaction atomique.
     */
    public Loan borrowBook(int studentId, int bookId) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                checkBusinessRules(cnx, studentId, bookId);

                LocalDate today = LocalDate.now();
                Loan loan = new Loan(studentId, bookId, today, today.plusDays(LOAN_DURATION_DAYS));
                Loan savedLoan = loanDao.save(cnx, loan);

                boolean decremented = bookDao.decrementAvailableCopies(cnx, bookId);
                if (!decremented) {
                    throw new BusinessRuleException("Aucun exemplaire disponible pour ce livre.");
                }

                cnx.commit();
                return loanDao.findById(savedLoan.getId()).orElse(savedLoan);
            } catch (Exception ex) {
                rollbackQuietly(cnx, ex);
                if (ex instanceof BusinessRuleException bre) {
                    throw bre;
                }
                if (ex instanceof DaoException de) {
                    throw de;
                }
                throw new DaoException("Emprunt impossible : transaction annulée (rollback).", ex);
            }
        } catch (SQLException ex) {
            throw new DaoException("Erreur de connexion lors de l'emprunt.", ex);
        }
    }

    /**
     * Enregistre le retour d'un emprunt, calcule la pénalité (100 FCFA/jour de retard)
     * et réincrémente le stock dans une seule transaction atomique.
     */
    public Loan returnBook(int loanId) {
        return returnBook(loanId, LocalDate.now());
    }

    public Loan returnBook(int loanId, LocalDate returnDate) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                Loan loan = loanDao.findById(cnx, loanId)
                        .orElseThrow(() -> new BusinessRuleException("Emprunt #" + loanId + " introuvable."));

                if (!loan.isActive()) {
                    throw new BusinessRuleException("L'emprunt #" + loanId + " a déjà été rendu le " + loan.getReturnDate() + ".");
                }

                int penalty = calculatePenalty(loan.getDueDate(), returnDate);
                boolean updated = loanDao.markReturned(cnx, loanId, returnDate, penalty);
                if (!updated) {
                    throw new BusinessRuleException("Impossible d'enregistrer le retour de l'emprunt #" + loanId + ".");
                }

                boolean incremented = bookDao.incrementAvailableCopies(cnx, loan.getBookId());
                if (!incremented) {
                    throw new DaoException("Incohérence de stock lors de la réincrémentation du livre #" + loan.getBookId());
                }

                cnx.commit();
                loan.setReturnDate(returnDate);
                loan.setPenalty(penalty);
                return loan;
            } catch (Exception ex) {
                rollbackQuietly(cnx, ex);
                if (ex instanceof BusinessRuleException bre) {
                    throw bre;
                }
                if (ex instanceof DaoException de) {
                    throw de;
                }
                throw new DaoException("Retour impossible : transaction annulée (rollback).", ex);
            }
        } catch (SQLException ex) {
            throw new DaoException("Erreur de connexion lors du retour du livre.", ex);
        }
    }

    public int calculatePenalty(LocalDate dueDate, LocalDate returnDate) {
        if (dueDate == null || returnDate == null) {
            return 0;
        }
        long overdueDays = ChronoUnit.DAYS.between(dueDate, returnDate);
        return overdueDays > 0 ? (int) overdueDays * DAILY_PENALTY_FCFA : 0;
    }

    public List<Loan> findActiveLoans() {
        return loanDao.findActiveLoans();
    }

    public List<Loan> findOverdueLoans() {
        return loanDao.findOverdueLoans();
    }

    public List<Loan> findAllLoans() {
        return loanDao.findAll();
    }

    private void checkBusinessRules(Connection cnx, int studentId, int bookId) throws SQLException {
        Student student = studentDao.findById(cnx, studentId)
                .orElseThrow(() -> new BusinessRuleException("Étudiant #" + studentId + " introuvable."));

        Book book = bookDao.findById(cnx, bookId)
                .orElseThrow(() -> new BusinessRuleException("Livre #" + bookId + " introuvable."));

        // Règle 1 : au moins un exemplaire disponible
        if (book.getAvailableCopies() < 1) {
            throw new BusinessRuleException(
                    "Règle métier (Stock) : aucun exemplaire disponible pour \"" + book.getTitle() + "\".");
        }

        // Règle 2 : l'étudiant a strictement moins de 3 emprunts en cours
        int activeLoans = loanDao.countActiveByStudentId(cnx, studentId);
        if (activeLoans >= MAX_ACTIVE_LOANS) {
            throw new BusinessRuleException(
                    "Règle métier (Limite) : " + student.getFullName() + " a déjà " + activeLoans
                            + " emprunt(s) en cours (maximum autorisé : " + MAX_ACTIVE_LOANS + ").");
        }

        // Règle 3 : l'étudiant n'a aucun emprunt en retard
        int overdueLoans = loanDao.countOverdueByStudentId(cnx, studentId);
        if (overdueLoans > 0) {
            throw new BusinessRuleException(
                    "Règle métier (Retard) : " + student.getFullName() + " possède " + overdueLoans
                            + " emprunt(s) en retard. Retour requis avant tout nouvel emprunt.");
        }
    }

    private void rollbackQuietly(Connection cnx, Exception original) {
        try {
            cnx.rollback();
        } catch (SQLException rollbackEx) {
            original.addSuppressed(rollbackEx);
        }
    }
}
