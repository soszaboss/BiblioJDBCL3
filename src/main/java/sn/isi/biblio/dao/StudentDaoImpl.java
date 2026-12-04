package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentDaoImpl implements StudentDao {

    @Override
    public Student save(Student entity) {
        String sql = """
                INSERT INTO student (student_number, last_name, first_name, email, program, level)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, entity.getStudentNumber());
            ps.setString(2, entity.getLastName());
            ps.setString(3, entity.getFirstName());
            ps.setString(4, entity.getEmail());
            ps.setString(5, entity.getProgram());
            ps.setString(6, entity.getLevel());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    entity.setId(keys.getInt(1));
                }
            }
            return entity;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors de l'ajout de l'étudiant", ex);
        }
    }

    @Override
    public Optional<Student> findById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return findById(cnx, id);
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors de la recherche de l'étudiant #" + id, ex);
        }
    }

    @Override
    public Optional<Student> findById(Connection cnx, int id) throws SQLException {
        String sql = "SELECT id, student_number, last_name, first_name, email, program, level FROM student WHERE id = ?";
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
    public Optional<Student> findByStudentNumber(String studentNumber) {
        String sql = "SELECT id, student_number, last_name, first_name, email, program, level FROM student WHERE LOWER(student_number) = LOWER(?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, studentNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors de la recherche par matricule", ex);
        }
    }

    @Override
    public Optional<Student> findByEmail(String email) {
        String sql = "SELECT id, student_number, last_name, first_name, email, program, level FROM student WHERE LOWER(email) = LOWER(?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors de la recherche par email", ex);
        }
    }

    @Override
    public List<Student> findAll() {
        String sql = "SELECT id, student_number, last_name, first_name, email, program, level FROM student ORDER BY id ASC";
        List<Student> students = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                students.add(mapRow(rs));
            }
            return students;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors du chargement des étudiants", ex);
        }
    }

    @Override
    public List<Student> searchByNumberOrName(String keyword) {
        String sql = """
                SELECT id, student_number, last_name, first_name, email, program, level
                FROM student
                WHERE LOWER(student_number) LIKE LOWER(?)
                   OR LOWER(last_name) LIKE LOWER(?)
                   OR LOWER(first_name) LIKE LOWER(?)
                ORDER BY last_name ASC, first_name ASC
                """;
        List<Student> students = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    students.add(mapRow(rs));
                }
            }
            return students;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors de la recherche d'étudiants", ex);
        }
    }

    @Override
    public boolean hasActiveLoans(int studentId) {
        String sql = "SELECT COUNT(*) FROM loan WHERE student_id = ? AND return_date IS NULL";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors de la vérification des emprunts actifs de l'étudiant #" + studentId, ex);
        }
    }

    @Override
    public boolean update(Student entity) {
        String sql = """
                UPDATE student
                SET student_number = ?, last_name = ?, first_name = ?, email = ?, program = ?, level = ?
                WHERE id = ?
                """;
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, entity.getStudentNumber());
            ps.setString(2, entity.getLastName());
            ps.setString(3, entity.getFirstName());
            ps.setString(4, entity.getEmail());
            ps.setString(5, entity.getProgram());
            ps.setString(6, entity.getLevel());
            ps.setInt(7, entity.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors de la modification de l'étudiant #" + entity.getId(), ex);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM student WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors de la suppression de l'étudiant #" + id, ex);
        }
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("id"),
                rs.getString("student_number"),
                rs.getString("last_name"),
                rs.getString("first_name"),
                rs.getString("email"),
                rs.getString("program"),
                rs.getString("level")
        );
    }
}
