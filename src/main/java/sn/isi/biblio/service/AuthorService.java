package sn.isi.biblio.service;

import sn.isi.biblio.dao.AuthorDao;
import sn.isi.biblio.dao.AuthorDaoImpl;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.BookDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;

import java.util.List;
import java.util.Optional;

public class AuthorService {

    private final AuthorDao authorDao;
    private final BookDao bookDao;

    public AuthorService() {
        this(new AuthorDaoImpl(), new BookDaoImpl());
    }

    public AuthorService(AuthorDao authorDao, BookDao bookDao) {
        this.authorDao = authorDao;
        this.bookDao = bookDao;
    }

    public Author create(String lastName, String firstName, String nationality) {
        String cleanLast = validateRequired(lastName, "Le nom de l'auteur est obligatoire.", 100);
        String cleanFirst = cleanOptional(firstName, 100);
        String cleanNat = cleanOptional(nationality, 60);
        return authorDao.save(new Author(cleanLast, cleanFirst, cleanNat));
    }

    public Author update(int id, String lastName, String firstName, String nationality) {
        Author existing = authorDao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Auteur #" + id + " introuvable."));

        existing.setLastName(validateRequired(lastName, "Le nom de l'auteur est obligatoire.", 100));
        existing.setFirstName(cleanOptional(firstName, 100));
        existing.setNationality(cleanOptional(nationality, 60));
        authorDao.update(existing);
        return existing;
    }

    public void delete(int id) {
        Author existing = authorDao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Auteur #" + id + " introuvable."));

        int bookCount = authorDao.countBooksByAuthorId(id);
        if (bookCount > 0) {
            throw new BusinessRuleException(
                    "Impossible de supprimer l'auteur \"" + existing.getFullName()
                            + "\" : il est encore associé à " + bookCount + " livre(s).");
        }
        authorDao.deleteById(id);
    }

    public List<Author> findAll() {
        return authorDao.findAll();
    }

    public Optional<Author> findById(int id) {
        return authorDao.findById(id);
    }

    public List<Author> searchByLastName(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return authorDao.findAll();
        }
        return authorDao.findByLastName(keyword.trim());
    }

    public List<Book> findBooksByAuthor(int authorId) {
        authorDao.findById(authorId)
                .orElseThrow(() -> new BusinessRuleException("Auteur #" + authorId + " introuvable."));
        return bookDao.findByAuthorId(authorId);
    }

    private String validateRequired(String value, String message, int maxLen) {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleException(message);
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLen) {
            throw new BusinessRuleException("Champ trop long (maximum " + maxLen + " caractères).");
        }
        return trimmed;
    }

    private String cleanOptional(String value, int maxLen) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLen) {
            throw new BusinessRuleException("Champ trop long (maximum " + maxLen + " caractères).");
        }
        return trimmed;
    }
}
