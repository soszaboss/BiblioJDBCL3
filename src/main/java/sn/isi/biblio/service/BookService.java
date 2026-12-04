package sn.isi.biblio.service;

import sn.isi.biblio.dao.AuthorDao;
import sn.isi.biblio.dao.AuthorDaoImpl;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.BookDaoImpl;
import sn.isi.biblio.dao.CategoryDao;
import sn.isi.biblio.dao.CategoryDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Book;

import java.util.List;
import java.util.Optional;

public class BookService {

    public static final int DEFAULT_PAGE_SIZE = 10;

    private final BookDao bookDao;
    private final CategoryDao categoryDao;
    private final AuthorDao authorDao;

    public BookService() {
        this(new BookDaoImpl(), new CategoryDaoImpl(), new AuthorDaoImpl());
    }

    public BookService(BookDao bookDao, CategoryDao categoryDao, AuthorDao authorDao) {
        this.bookDao = bookDao;
        this.categoryDao = categoryDao;
        this.authorDao = authorDao;
    }

    public Book create(Book book) {
        validateBook(book, null);
        book.setAvailableCopies(book.getTotalCopies());
        return bookDao.save(book);
    }

    public Book update(Book book) {
        if (book.getId() == null) {
            throw new BusinessRuleException("L'identifiant du livre est obligatoire pour la modification.");
        }
        Book existing = bookDao.findById(book.getId())
                .orElseThrow(() -> new BusinessRuleException("Livre #" + book.getId() + " introuvable."));

        int borrowedCopies = existing.getTotalCopies() - existing.getAvailableCopies();
        if (book.getTotalCopies() < borrowedCopies) {
            throw new BusinessRuleException(
                    "Le nombre total d'exemplaires (" + book.getTotalCopies()
                            + ") ne peut pas être inférieur aux " + borrowedCopies + " exemplaire(s) actuellement emprunté(s).");
        }
        book.setAvailableCopies(book.getTotalCopies() - borrowedCopies);
        validateBook(book, book.getId());
        bookDao.update(book);
        return bookDao.findById(book.getId()).orElse(book);
    }

    public void delete(int id) {
        Book existing = bookDao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Livre #" + id + " introuvable."));

        if (bookDao.hasActiveLoans(id)) {
            throw new BusinessRuleException(
                    "Impossible de supprimer le livre \"" + existing.getTitle()
                            + "\" : au moins un emprunt est actuellement en cours.");
        }
        bookDao.deleteById(id);
    }

    public Optional<Book> findById(int id) {
        return bookDao.findById(id);
    }

    public List<Book> findAll() {
        return bookDao.findAll();
    }

    public List<Book> findPage(int pageNumber, int pageSize) {
        int safePage = Math.max(1, pageNumber);
        int safeSize = Math.max(1, pageSize);
        int offset = (safePage - 1) * safeSize;
        return bookDao.findAllPaginated(safeSize, offset);
    }

    public int countAll() {
        return bookDao.countAll();
    }

    public int getTotalPages(int pageSize) {
        int total = bookDao.countAll();
        return Math.max(1, (int) Math.ceil((double) total / Math.max(1, pageSize)));
    }

    public List<Book> searchByTitle(String keyword) {
        return bookDao.findByTitle(keyword == null ? "" : keyword.trim());
    }

    public Optional<Book> searchByIsbn(String isbn) {
        if (isbn == null || isbn.isBlank()) {
            return Optional.empty();
        }
        return bookDao.findByIsbn(isbn.trim());
    }

    public List<Book> searchByAuthor(String keyword) {
        return bookDao.findByAuthorName(keyword == null ? "" : keyword.trim());
    }

    public List<Book> searchByCategory(String keyword) {
        return bookDao.findByCategoryLabel(keyword == null ? "" : keyword.trim());
    }

    private void validateBook(Book book, Integer currentId) {
        if (book.getIsbn() == null || book.getIsbn().isBlank()) {
            throw new BusinessRuleException("L'ISBN est obligatoire.");
        }
        book.setIsbn(book.getIsbn().trim());
        if (book.getIsbn().length() > 17) {
            throw new BusinessRuleException("L'ISBN ne doit pas dépasser 17 caractères.");
        }
        Optional<Book> duplicateIsbn = bookDao.findByIsbn(book.getIsbn());
        if (duplicateIsbn.isPresent() && !duplicateIsbn.get().getId().equals(currentId)) {
            throw new BusinessRuleException("Un livre avec l'ISBN \"" + book.getIsbn() + "\" existe déjà.");
        }

        if (book.getTitle() == null || book.getTitle().isBlank()) {
            throw new BusinessRuleException("Le titre du livre est obligatoire.");
        }
        book.setTitle(book.getTitle().trim());

        if (book.getPageCount() != null && book.getPageCount() <= 0) {
            throw new BusinessRuleException("Le nombre de pages doit être strictement positif.");
        }
        if (book.getTotalCopies() < 0) {
            throw new BusinessRuleException("Le nombre total d'exemplaires ne peut pas être négatif.");
        }
        if (categoryDao.findById(book.getCategoryId()).isEmpty()) {
            throw new BusinessRuleException("La catégorie #" + book.getCategoryId() + " n'existe pas.");
        }
        if (authorDao.findById(book.getAuthorId()).isEmpty()) {
            throw new BusinessRuleException("L'auteur #" + book.getAuthorId() + " n'existe pas.");
        }
    }
}
