package sn.isi.biblio.dao;

import sn.isi.biblio.model.Book;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface BookDao extends GenericDao<Book, Integer> {

    Optional<Book> findById(Connection cnx, int id) throws SQLException;

    Optional<Book> findByIsbn(String isbn);

    List<Book> findAllPaginated(int limit, int offset);

    int countAll();

    List<Book> findByTitle(String keyword);

    List<Book> findByAuthorName(String keyword);

    List<Book> findByCategoryLabel(String keyword);

    List<Book> findByAuthorId(int authorId);

    boolean hasActiveLoans(int bookId);

    boolean decrementAvailableCopies(Connection cnx, int bookId) throws SQLException;

    boolean incrementAvailableCopies(Connection cnx, int bookId) throws SQLException;
}
