package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Loan;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LoanDaoImpl implements LoanDao {

    private static final String BASE_SELECT = """
            SELECT l.id, l.student_id, l.book_id, l.loan_date, l.due_date, l.return_date, l.penalty,
                   s.student_number, s.first_name AS student_first_name, s.last_name AS student_last_name,
                   b.title AS book_title, b.isbn AS book_isbn
            FROM loan l
            JOIN student s ON l.student_id = s.id
            JOIN book b ON l.book_id = b.id
            """;

    @Override
    public Loan save(Loan entity) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return save(cnx, entity);
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors de l'enregistrement de l'emprunt", ex);
        }
    }

    @Override
    public Loan save(Connection cnx, Loan entity) throws SQLException {
        String sql = """
                INSERT INTO loan (student_id, book_id, loan_date, due_date, return_date, penalty)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, entity.getStudentId());
            ps.setInt(2, entity.getBookId());
            ps.setDate(3, Date.valueOf(entity.getLoanDate()));
            ps.setDate(4, Date.valueOf(entity.getDueDate()));
            if (entity.getReturnDate() != null) {
                ps.setDate(5, Date.valueOf(entity.getReturnDate()));
            } else {
                ps.setNull(5, Types.DATE);
            }
            ps.setInt(6, entity.getPenalty());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    entity.setId(keys.getInt(1));
                }
            }
            return entity;
        }
    }

    @Override
    public Optional<Loan> findById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return findById(cnx, id);
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors de la recherche de l'emprunt #" + id, ex);
        }
    }

    @Override
    public Optional<Loan> findById(Connection cnx, int id) throws SQLException {
        String sql = BASE_SELECT + " WHERE l.id = ?";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        }
    }

    @Override
    public List<Loan> findAll() {
        String sql = BASE_SELECT + " ORDER BY l.loan_date DESC, l.id DESC";
        return queryList(sql, "du chargement des emprunts");
    }

    @Override
    public List<Loan> findByStudentId(int studentId) {
        String sql = BASE_SELECT + " WHERE l.student_id = ? ORDER BY l.loan_date DESC, l.id DESC";
        List<Loan> loans = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    loans.add(mapRow(rs));
                }
            }
            return loans;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors du chargement de l'historique d'emprunts de l'étudiant #" + studentId, ex);
        }
    }

    @Override
    public List<Loan> findActiveLoans() {
        String sql = BASE_SELECT + " WHERE l.return_date IS NULL ORDER BY l.due_date ASC, l.id ASC";
        return queryList(sql, "du chargement des emprunts en cours");
    }

    @Override
    public List<Loan> findOverdueLoans() {
        String sql = BASE_SELECT + " WHERE l.return_date IS NULL AND l.due_date < CURRENT_DATE ORDER BY l.due_date ASC";
        return queryList(sql, "du chargement des emprunts en retard");
    }

    @Override
    public int countActiveByStudentId(Connection cnx, int studentId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM loan WHERE student_id = ? AND return_date IS NULL";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    @Override
    public int countOverdueByStudentId(Connection cnx, int studentId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM loan WHERE student_id = ? AND return_date IS NULL AND due_date < CURRENT_DATE";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    @Override
    public boolean markReturned(Connection cnx, int loanId, LocalDate returnDate, int penalty) throws SQLException {
        String sql = "UPDATE loan SET return_date = ?, penalty = ? WHERE id = ? AND return_date IS NULL";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(returnDate));
            ps.setInt(2, penalty);
            ps.setInt(3, loanId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean update(Loan entity) {
        String sql = """
                UPDATE loan
                SET student_id = ?, book_id = ?, loan_date = ?, due_date = ?, return_date = ?, penalty = ?
                WHERE id = ?
                """;
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, entity.getStudentId());
            ps.setInt(2, entity.getBookId());
            ps.setDate(3, Date.valueOf(entity.getLoanDate()));
            ps.setDate(4, Date.valueOf(entity.getDueDate()));
            if (entity.getReturnDate() != null) {
                ps.setDate(5, Date.valueOf(entity.getReturnDate()));
            } else {
                ps.setNull(5, Types.DATE);
            }
            ps.setInt(6, entity.getPenalty());
            ps.setInt(7, entity.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors de la mise à jour de l'emprunt #" + entity.getId(), ex);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM loan WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors de la suppression de l'emprunt #" + id, ex);
        }
    }

    private List<Loan> queryList(String sql, String context) {
        List<Loan> loans = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                loans.add(mapRow(rs));
            }
            return loans;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors " + context, ex);
        }
    }

    private Loan mapRow(ResultSet rs) throws SQLException {
        Loan loan = new Loan();
        loan.setId(rs.getInt("id"));
        loan.setStudentId(rs.getInt("student_id"));
        loan.setBookId(rs.getInt("book_id"));
        Date lDate = rs.getDate("loan_date");
        loan.setLoanDate(lDate != null ? lDate.toLocalDate() : null);
        Date dDate = rs.getDate("due_date");
        loan.setDueDate(dDate != null ? dDate.toLocalDate() : null);
        Date rDate = rs.getDate("return_date");
        loan.setReturnDate(rDate != null ? rDate.toLocalDate() : null);
        loan.setPenalty(rs.getInt("penalty"));
        loan.setStudentNumber(rs.getString("student_number"));
        String first = rs.getString("student_first_name");
        String last = rs.getString("student_last_name");
        loan.setStudentFullName(((first != null ? first : "") + " " + (last != null ? last : "")).trim());
        loan.setBookTitle(rs.getString("book_title"));
        loan.setBookIsbn(rs.getString("book_isbn"));
        return loan;
    }
}
