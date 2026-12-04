package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.stats.BookStat;
import sn.isi.biblio.model.stats.CategoryStat;
import sn.isi.biblio.model.stats.OccupancyStat;
import sn.isi.biblio.model.stats.StudentStat;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO dédié aux statistiques — tous les calculs d'agrégation sont effectués en SQL
 * (GROUP BY, COUNT, SUM, JOIN), jamais en Java.
 */
public class StatisticsDaoImpl implements StatisticsDao {

    @Override
    public List<BookStat> findTop5MostBorrowedBooks() {
        String sql = """
                SELECT b.id, b.title, a.first_name, a.last_name, COUNT(l.id) AS loan_count
                FROM loan l
                JOIN book b ON l.book_id = b.id
                JOIN author a ON b.author_id = a.id
                GROUP BY b.id, b.title, a.first_name, a.last_name
                ORDER BY loan_count DESC, b.title ASC
                LIMIT 5
                """;
        List<BookStat> stats = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String first = rs.getString("first_name");
                String last = rs.getString("last_name");
                String authorName = ((first != null ? first : "") + " " + (last != null ? last : "")).trim();
                stats.add(new BookStat(
                        rs.getInt("id"),
                        rs.getString("title"),
                        authorName,
                        rs.getInt("loan_count")
                ));
            }
            return stats;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors du calcul du Top 5 des livres empruntés", ex);
        }
    }

    @Override
    public List<CategoryStat> findLoanCountByCategory() {
        String sql = """
                SELECT c.id, c.label, COUNT(l.id) AS loan_count
                FROM category c
                LEFT JOIN book b ON b.category_id = c.id
                LEFT JOIN loan l ON l.book_id = b.id
                GROUP BY c.id, c.label
                ORDER BY loan_count DESC, c.label ASC
                """;
        List<CategoryStat> stats = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                stats.add(new CategoryStat(
                        rs.getInt("id"),
                        rs.getString("label"),
                        rs.getInt("loan_count")
                ));
            }
            return stats;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors du calcul des emprunts par catégorie", ex);
        }
    }

    @Override
    public List<StudentStat> findTop5MostActiveStudents() {
        String sql = """
                SELECT s.id, s.student_number, s.first_name, s.last_name, s.level, COUNT(l.id) AS loan_count
                FROM loan l
                JOIN student s ON l.student_id = s.id
                GROUP BY s.id, s.student_number, s.first_name, s.last_name, s.level
                ORDER BY loan_count DESC, s.last_name ASC
                LIMIT 5
                """;
        List<StudentStat> stats = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String fullName = (rs.getString("first_name") + " " + rs.getString("last_name")).trim();
                stats.add(new StudentStat(
                        rs.getInt("id"),
                        rs.getString("student_number"),
                        fullName,
                        rs.getString("level"),
                        rs.getInt("loan_count")
                ));
            }
            return stats;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors du calcul du Top 5 des étudiants actifs", ex);
        }
    }

    @Override
    public OccupancyStat getOccupancyStat() {
        String sql = """
                SELECT COUNT(*) AS total_titles,
                       COALESCE(SUM(total_copies), 0) AS total_copies,
                       COALESCE(SUM(available_copies), 0) AS available_copies,
                       COALESCE(SUM(total_copies - available_copies), 0) AS borrowed_copies,
                       CASE
                           WHEN COALESCE(SUM(total_copies), 0) = 0 THEN 0.0
                           ELSE (SUM(total_copies - available_copies) * 100.0) / SUM(total_copies)
                       END AS occupancy_rate
                FROM book
                """;
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new OccupancyStat(
                        rs.getInt("total_titles"),
                        rs.getInt("total_copies"),
                        rs.getInt("available_copies"),
                        rs.getInt("borrowed_copies"),
                        rs.getDouble("occupancy_rate")
                );
            }
            return new OccupancyStat(0, 0, 0, 0, 0.0);
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors du calcul du taux d'occupation du fonds", ex);
        }
    }

    @Override
    public int countActiveLoans() {
        String sql = "SELECT COUNT(*) FROM loan WHERE return_date IS NULL";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors du comptage des emprunts en cours", ex);
        }
    }

    @Override
    public int countOverdueLoans() {
        String sql = "SELECT COUNT(*) FROM loan WHERE return_date IS NULL AND due_date < CURRENT_DATE";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors du comptage des emprunts en retard", ex);
        }
    }
}
