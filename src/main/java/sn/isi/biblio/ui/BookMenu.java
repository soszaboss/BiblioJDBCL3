package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;
import sn.isi.biblio.service.AuthorService;
import sn.isi.biblio.service.BookService;
import sn.isi.biblio.service.CategoryService;

import java.util.List;
import java.util.Optional;

public class BookMenu {

    private final InputHelper input;
    private final BookService bookService;
    private final CategoryService categoryService;
    private final AuthorService authorService;

    public BookMenu(InputHelper input, BookService bookService,
                    CategoryService categoryService, AuthorService authorService) {
        this.input = input;
        this.bookService = bookService;
        this.categoryService = categoryService;
        this.authorService = authorService;
    }

    public void show() {
        int currentPage = 1;
        boolean back = false;
        while (!back) {
            int totalPages = bookService.getTotalPages(BookService.DEFAULT_PAGE_SIZE);
            if (currentPage > totalPages) {
                currentPage = totalPages;
            }
            List<Book> books = bookService.findPage(currentPage, BookService.DEFAULT_PAGE_SIZE);
            int offset = (currentPage - 1) * BookService.DEFAULT_PAGE_SIZE;

            ConsoleTheme.printHeader(
                    "MODULE 3 — CATALOGUE DES LIVRES",
                    "Page " + currentPage + " / " + totalPages + " (LIMIT 10 OFFSET " + offset + ")"
            );
            renderBooksTable(books);

            System.out.println();
            System.out.println("  " + ConsoleTheme.primary("[N]") + " Suivant   "
                    + ConsoleTheme.primary("[P]") + " Précédent   "
                    + ConsoleTheme.primary("[D]") + " Détail   "
                    + ConsoleTheme.primary("[R]") + " Rechercher");
            System.out.println("  " + ConsoleTheme.primary("[1]") + " Ajouter   "
                    + ConsoleTheme.primary("[2]") + " Modifier    "
                    + ConsoleTheme.primary("[3]") + " Supprimer   "
                    + ConsoleTheme.muted("[0] Retour"));
            System.out.println();

            String choice = input.readLine("Action [N/P/D/R/1-3, 0]").toUpperCase();
            try {
                switch (choice) {
                    case "N" -> {
                        if (currentPage < totalPages) {
                            currentPage++;
                        }
                    }
                    case "P" -> {
                        if (currentPage > 1) {
                            currentPage--;
                        }
                    }
                    case "D" -> showBookDetail();
                    case "R" -> searchBooks();
                    case "1" -> addBook();
                    case "2" -> updateBook();
                    case "3" -> deleteBook();
                    case "0" -> back = true;
                    default -> ConsoleTheme.printErrorBox("CHOIX INVALIDE", "Option non reconnue.");
                }
            } catch (BusinessRuleException ex) {
                ConsoleTheme.printErrorBox("OPÉRATION REFUSÉE", ex.getMessage());
                input.pause();
            } catch (DaoException ex) {
                ConsoleTheme.printErrorBox("ERREUR BASE DE DONNÉES", ex.getMessage());
                input.pause();
            }
        }
    }

    private void renderBooksTable(List<Book> books) {
        TableRenderer table = new TableRenderer("ID", "ISBN", "TITRE", "AUTEUR", "STOCK");
        for (Book b : books) {
            table.addRow(
                    ConsoleTheme.bold(String.format("%02d", b.getId())),
                    ConsoleTheme.truncate(b.getIsbn(), 17),
                    ConsoleTheme.truncate(b.getTitle(), 28),
                    ConsoleTheme.truncate(b.getAuthorFullName(), 18),
                    ConsoleTheme.stockBadge(b.getAvailableCopies(), b.getTotalCopies())
            );
        }
        table.print();
    }

    private void showBookDetail() {
        int id = input.readInt("ID du livre à consulter");
        Book b = bookService.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Livre #" + id + " introuvable."));

        String year = b.getPublicationYear() != null ? String.valueOf(b.getPublicationYear()) : "N/A";
        String pages = b.getPageCount() != null ? b.getPageCount() + " pages" : "N/A";
        String publisher = b.getPublisher() != null ? b.getPublisher() : "Non renseigné";
        String authorInfo = b.getAuthorFullName()
                + (b.getAuthorNationality() != null ? " (" + b.getAuthorNationality() + ")" : "");

        ConsoleTheme.printInfoBox(
                "FICHE DÉTAILLÉE (JOIN) — Livre #" + String.format("%02d", b.getId()),
                ConsoleTheme.bold(b.getTitle()) + "  •  ISBN : " + b.getIsbn(),
                "Auteur : " + ConsoleTheme.primary(authorInfo),
                "Catégorie : " + ConsoleTheme.primary(b.getCategoryLabel()) + "  •  Année : " + year + "  •  " + pages,
                "Éditeur : " + publisher,
                "Disponibilité : " + ConsoleTheme.stockBadge(b.getAvailableCopies(), b.getTotalCopies())
                        + "  (" + b.getAvailableCopies() + " disponible(s) / " + b.getTotalCopies() + " total)"
        );
        input.pause();
    }

    private void searchBooks() {
        System.out.println();
        System.out.println("  " + ConsoleTheme.primary("[1]") + " Par titre   "
                + ConsoleTheme.primary("[2]") + " Par ISBN   "
                + ConsoleTheme.primary("[3]") + " Par auteur   "
                + ConsoleTheme.primary("[4]") + " Par catégorie");
        String mode = input.readLine("Critère de recherche [1-4]");

        List<Book> results;
        switch (mode) {
            case "1" -> results = bookService.searchByTitle(input.readRequired("Mot-clé dans le titre"));
            case "2" -> {
                Optional<Book> found = bookService.searchByIsbn(input.readRequired("ISBN exact"));
                results = found.map(List::of).orElse(List.of());
            }
            case "3" -> results = bookService.searchByAuthor(input.readRequired("Nom ou prénom de l'auteur"));
            case "4" -> results = bookService.searchByCategory(input.readRequired("Libellé de catégorie"));
            default -> {
                ConsoleTheme.printErrorBox("CRITÈRE INVALIDE", "Veuillez choisir entre 1 et 4.");
                return;
            }
        }

        ConsoleTheme.printHeader("RÉSULTATS DE RECHERCHE", results.size() + " livre(s) trouvé(s)");
        renderBooksTable(results);
        input.pause();
    }

    private void addBook() {
        ConsoleTheme.printHeader("AJOUT D'UN LIVRE", "Nouveau titre");
        String isbn = input.readRequired("ISBN (ex: 978-2-10-081234-1)");
        String title = input.readRequired("Titre");
        Integer year = input.readOptionalInt("Année de publication", null);
        String publisher = input.readLine("Éditeur [optionnel]");
        Integer pages = input.readOptionalInt("Nombre de pages (> 0)", null);
        int totalCopies = input.readInt("Nombre d'exemplaires total");

        printAvailableCategories();
        int categoryId = input.readInt("ID de la catégorie");

        printAvailableAuthors();
        int authorId = input.readInt("ID de l'auteur");

        Book book = new Book(
                isbn, title, year,
                publisher.isEmpty() ? null : publisher,
                pages, totalCopies, totalCopies,
                categoryId, authorId
        );
        Book saved = bookService.create(book);
        ConsoleTheme.printSuccessBox(
                "LIVRE AJOUTÉ",
                "Livre #" + saved.getId() + " : " + ConsoleTheme.bold(saved.getTitle()) + " (" + saved.getTotalCopies() + " ex.)"
        );
        input.pause();
    }

    private void updateBook() {
        int id = input.readInt("ID du livre à modifier");
        Book existing = bookService.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Livre #" + id + " introuvable."));

        existing.setIsbn(input.readWithDefault("ISBN", existing.getIsbn()));
        existing.setTitle(input.readWithDefault("Titre", existing.getTitle()));
        existing.setPublicationYear(input.readOptionalInt("Année", existing.getPublicationYear()));
        existing.setPublisher(input.readWithDefault("Éditeur", existing.getPublisher()));
        existing.setPageCount(input.readOptionalInt("Pages", existing.getPageCount()));
        existing.setTotalCopies(input.readIntWithDefault("Total exemplaires", existing.getTotalCopies()));

        printAvailableCategories();
        existing.setCategoryId(input.readIntWithDefault("ID catégorie", existing.getCategoryId()));

        printAvailableAuthors();
        existing.setAuthorId(input.readIntWithDefault("ID auteur", existing.getAuthorId()));

        Book updated = bookService.update(existing);
        ConsoleTheme.printSuccessBox(
                "LIVRE MODIFIÉ",
                "Livre #" + updated.getId() + " mis à jour : " + ConsoleTheme.bold(updated.getTitle())
        );
        input.pause();
    }

    private void deleteBook() {
        int id = input.readInt("ID du livre à supprimer");
        if (!input.confirm("Confirmer la suppression du livre #" + id)) {
            return;
        }
        bookService.delete(id);
        ConsoleTheme.printSuccessBox("LIVRE SUPPRIMÉ", "Le livre #" + id + " a été supprimé du catalogue.");
        input.pause();
    }

    private void printAvailableCategories() {
        System.out.println();
        ConsoleTheme.printSectionTitle("Catégories disponibles");
        for (Category c : categoryService.findAllWithBookCount()) {
            System.out.println("    " + ConsoleTheme.primary(String.format("[%02d]", c.getId())) + " " + c.getLabel());
        }
    }

    private void printAvailableAuthors() {
        System.out.println();
        ConsoleTheme.printSectionTitle("Auteurs disponibles");
        for (Author a : authorService.findAll()) {
            System.out.println("    " + ConsoleTheme.primary(String.format("[%02d]", a.getId())) + " " + a.getFullName());
        }
    }
}
