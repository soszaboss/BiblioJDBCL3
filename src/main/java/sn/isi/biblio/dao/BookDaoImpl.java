package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookDaoImpl implements BookDao {

    private static final String BASE_SELECT = """
            SELECT b.id, b.isbn, b.title, b.publication_year, b.publisher, b.page_count,
                   b.total_copies, b.available_copies, b.category_id, b.author_id,
                   c.label AS category_label,
                   a.first_name AS author_first_name,
                   a.last_name AS author_last_name,
                   a.nationality AS author_nationality
            FROM book b
            JOIN category c ON b.category_id = c.id
            JOIN author a ON b.author_id = a.id
            """;

    @Override
    public Book save(Book entity) {
        String sql = """
                INSERT INTO book (isbn, title, publication_year, publisher, page_count,
                                  total_copies, available_copies, category_id, author_id)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, entity.getIsbn());
            ps.setString(2, entity.getTitle());
            if (entity.getPublicationYear() != null) {
                ps.setInt(3, entity.getPublicationYear());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setString(4, entity.getPublisher());
            if (entity.getPageCount() != null) {
                ps.setInt(5, entity.getPageCount());
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            ps.setInt(6, entity.getTotalCopies());
            ps.setInt(7, entity.getAvailableCopies());
            ps.setInt(8, entity.getCategoryId());
            ps.setInt(9, entity.getAuthorId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    entity.setId(keys.getInt(1));
                }
            }
            return entity;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors de l'ajout du livre", ex);
        }
    }

    @Override
    public Optional<Book> findById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return findById(cnx, id);
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors de la recherche du livre #" + id, ex);
        }
    }

    @Override
    public Optional<Book> findById(Connection cnx, int id) throws SQLException {
        String sql = BASE_SELECT + " WHERE b.id = ?";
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
    public Optional<Book> findByIsbn(String isbn) {
        String sql = BASE_SELECT + " WHERE LOWER(b.isbn) = LOWER(?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, isbn);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors de la recherche du livre par ISBN", ex);
        }
    }

    @Override
    public List<Book> findAll() {
        String sql = BASE_SELECT + " ORDER BY b.id ASC";
        List<Book> books = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                books.add(mapRow(rs));
            }
            return books;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors du chargement des livres", ex);
        }
    }

    @Override
    public List<Book> findAllPaginated(int limit, int offset) {
        String sql = BASE_SELECT + " ORDER BY b.id ASC LIMIT ? OFFSET ?";
        List<Book> books = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    books.add(mapRow(rs));
                }
            }
            return books;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors du chargement paginé des livres", ex);
        }
    }

    @Override
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM book";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors du comptage des livres", ex);
        }
    }

    @Override
    public List<Book> findByTitle(String keyword) {
        String sql = BASE_SELECT + " WHERE LOWER(b.title) LIKE LOWER(?) ORDER BY b.title ASC";
        return searchWithKeyword(sql, "%" + keyword + "%", "titre");
    }

    @Override
    public List<Book> findByAuthorName(String keyword) {
        String sql = BASE_SELECT
                + " WHERE LOWER(a.last_name) LIKE LOWER(?) OR LOWER(a.first_name) LIKE LOWER(?) ORDER BY b.title ASC";
        List<Book> books = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    books.add(mapRow(rs));
                }
            }
            return books;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors de la recherche de livres par auteur", ex);
        }
    }

    @Override
    public List<Book> findByCategoryLabel(String keyword) {
        String sql = BASE_SELECT + " WHERE LOWER(c.label) LIKE LOWER(?) ORDER BY b.title ASC";
        return searchWithKeyword(sql, "%" + keyword + "%", "catégorie");
    }

    @Override
    public List<Book> findByAuthorId(int authorId) {
        String sql = BASE_SELECT + " WHERE b.author_id = ? ORDER BY b.publication_year DESC, b.title ASC";
        List<Book> books = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, authorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    books.add(mapRow(rs));
                }
            }
            return books;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors du chargement des livres de l'auteur #" + authorId, ex);
        }
    }

    @Override
    public boolean hasActiveLoans(int bookId) {
        String sql = "SELECT COUNT(*) FROM loan WHERE book_id = ? AND return_date IS NULL";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors de la vérification des emprunts en cours du livre #" + bookId, ex);
        }
    }

    @Override
    public boolean update(Book entity) {
        String sql = """
                UPDATE book
                SET isbn = ?, title = ?, publication_year = ?, publisher = ?, page_count = ?,
                    total_copies = ?, available_copies = ?, category_id = ?, author_id = ?
                WHERE id = ?
                """;
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, entity.getIsbn());
            ps.setString(2, entity.getTitle());
            if (entity.getPublicationYear() != null) {
                ps.setInt(3, entity.getPublicationYear());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setString(4, entity.getPublisher());
            if (entity.getPageCount() != null) {
                ps.setInt(5, entity.getPageCount());
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            ps.setInt(6, entity.getTotalCopies());
            ps.setInt(7, entity.getAvailableCopies());
            ps.setInt(8, entity.getCategoryId());
            ps.setInt(9, entity.getAuthorId());
            ps.setInt(10, entity.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors de la modification du livre #" + entity.getId(), ex);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM book WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors de la suppression du livre #" + id, ex);
        }
    }

    @Override
    public boolean decrementAvailableCopies(Connection cnx, int bookId) throws SQLException {
        String sql = "UPDATE book SET available_copies = available_copies - 1 WHERE id = ? AND available_copies > 0";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean incrementAvailableCopies(Connection cnx, int bookId) throws SQLException {
        String sql = "UPDATE book SET available_copies = available_copies + 1 WHERE id = ? AND available_copies < total_copies";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            return ps.executeUpdate() > 0;
        }
    }

    private List<Book> searchWithKeyword(String sql, String pattern, String field) {
        List<Book> books = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    books.add(mapRow(rs));
                }
            }
            return books;
        } catch (SQLException ex) {
            throw new DaoException("Erreur lors de la recherche de livres par " + field, ex);
        }
    }

    private Book mapRow(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setId(rs.getInt("id"));
        book.setIsbn(rs.getString("isbn"));
        book.setTitle(rs.getString("title"));
        int pubYear = rs.getInt("publication_year");
        book.setPublicationYear(rs.wasNull() ? null : pubYear);
        book.setPublisher(rs.getString("publisher"));
        int pages = rs.getInt("page_count");
        book.setPageCount(rs.wasNull() ? null : pages);
        book.setTotalCopies(rs.getInt("total_copies"));
        book.setAvailableCopies(rs.getInt("available_copies"));
        book.setCategoryId(rs.getInt("category_id"));
        book.setAuthorId(rs.getInt("author_id"));
        book.setCategoryLabel(rs.getString("category_label"));
        String first = rs.getString("author_first_name");
        String last = rs.getString("author_last_name");
        book.setAuthorFullName(((first != null ? first : "") + " " + (last != null ? last : "")).trim());
        book.setAuthorNationality(rs.getString("author_nationality"));
        return book;
    }
}
