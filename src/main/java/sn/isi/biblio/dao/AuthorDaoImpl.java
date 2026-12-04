package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AuthorDaoImpl implements AuthorDao {

    @Override
    public Author save(Author entity) {
        String sql = "INSERT INTO author (last_name, first_name, nationality) VALUES (?, ?, ?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, entity.getLastName());
            ps.setString(2, entity.getFirstName());
            ps.setString(3, entity.getNationality());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    entity.setId(keys.getInt(1));
                }
            }
            return entity;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors de l'ajout de l'auteur", ex);
        }
    }

    @Override
    public Optional<Author> findById(Integer id) {
        String sql = """
                SELECT a.id, a.last_name, a.first_name, a.nationality, COUNT(b.id) AS book_count
                FROM author a
                LEFT JOIN book b ON b.author_id = a.id
                WHERE a.id = ?
                GROUP BY a.id, a.last_name, a.first_name, a.nationality
                """;
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors de la recherche de l'auteur #" + id, ex);
        }
    }

    @Override
    public List<Author> findAll() {
        String sql = """
                SELECT a.id, a.last_name, a.first_name, a.nationality, COUNT(b.id) AS book_count
                FROM author a
                LEFT JOIN book b ON b.author_id = a.id
                GROUP BY a.id, a.last_name, a.first_name, a.nationality
                ORDER BY a.last_name ASC, a.first_name ASC
                """;
        List<Author> authors = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                authors.add(mapRow(rs));
            }
            return authors;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors du chargement des auteurs", ex);
        }
    }

    @Override
    public List<Author> findByLastName(String keyword) {
        String sql = """
                SELECT a.id, a.last_name, a.first_name, a.nationality, COUNT(b.id) AS book_count
                FROM author a
                LEFT JOIN book b ON b.author_id = a.id
                WHERE LOWER(a.last_name) LIKE LOWER(?)
                GROUP BY a.id, a.last_name, a.first_name, a.nationality
                ORDER BY a.last_name ASC, a.first_name ASC
                """;
        List<Author> authors = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    authors.add(mapRow(rs));
                }
            }
            return authors;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors de la recherche d'auteurs", ex);
        }
    }

    @Override
    public int countBooksByAuthorId(int authorId) {
        String sql = "SELECT COUNT(*) FROM book WHERE author_id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, authorId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors du comptage des livres de l'auteur #" + authorId, ex);
        }
    }

    @Override
    public boolean update(Author entity) {
        String sql = "UPDATE author SET last_name = ?, first_name = ?, nationality = ? WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, entity.getLastName());
            ps.setString(2, entity.getFirstName());
            ps.setString(3, entity.getNationality());
            ps.setInt(4, entity.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors de la modification de l'auteur #" + entity.getId(), ex);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM author WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors de la suppression de l'auteur #" + id, ex);
        }
    }

    private Author mapRow(ResultSet rs) throws SQLException {
        Author author = new Author(
                rs.getInt("id"),
                rs.getString("last_name"),
                rs.getString("first_name"),
                rs.getString("nationality")
        );
        author.setBookCount(rs.getInt("book_count"));
        return author;
    }
}
