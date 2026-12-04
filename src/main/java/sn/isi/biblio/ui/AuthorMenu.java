package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.service.AuthorService;

import java.util.List;

public class AuthorMenu {

    private final InputHelper input;
    private final AuthorService authorService;

    public AuthorMenu(InputHelper input, AuthorService authorService) {
        this.input = input;
        this.authorService = authorService;
    }

    public void show() {
        boolean back = false;
        while (!back) {
            List<Author> authors = authorService.findAll();
            ConsoleTheme.printHeader("MODULE 2 — AUTEURS", authors.size() + " auteur(s) enregistré(s)");
            renderAuthorsTable(authors);

            System.out.println();
            System.out.println("  " + ConsoleTheme.primary("[1]") + " Ajouter   "
                    + ConsoleTheme.primary("[2]") + " Modifier   "
                    + ConsoleTheme.primary("[3]") + " Supprimer   "
                    + ConsoleTheme.primary("[4]") + " Rechercher   "
                    + ConsoleTheme.primary("[5]") + " Livres d'un auteur   "
                    + ConsoleTheme.muted("[0] Retour"));
            System.out.println();

            String choice = input.readLine("Action [1-5, 0 pour retour]");
            try {
                switch (choice) {
                    case "1" -> addAuthor();
                    case "2" -> updateAuthor();
                    case "3" -> deleteAuthor();
                    case "4" -> searchAuthor();
                    case "5" -> showAuthorBooks();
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

    private void renderAuthorsTable(List<Author> authors) {
        TableRenderer table = new TableRenderer("ID", "NOM", "PRÉNOM", "NATIONALITÉ", "LIVRES");
        for (Author a : authors) {
            table.addRow(
                    ConsoleTheme.bold(String.format("%02d", a.getId())),
                    ConsoleTheme.bold(ConsoleTheme.truncate(a.getLastName(), 18)),
                    ConsoleTheme.truncate(a.getFirstName() != null ? a.getFirstName() : "-", 18),
                    ConsoleTheme.truncate(a.getNationality() != null ? a.getNationality() : "-", 16),
                    ConsoleTheme.primary(String.valueOf(a.getBookCount()))
            );
        }
        table.print();
    }

    private void addAuthor() {
        String lastName = input.readRequired("Nom");
        String firstName = input.readLine("Prénom [optionnel]");
        String nationality = input.readLine("Nationalité [optionnel]");
        Author created = authorService.create(lastName, firstName, nationality);
        ConsoleTheme.printSuccessBox(
                "AUTEUR AJOUTÉ",
                "Auteur #" + created.getId() + " : " + ConsoleTheme.bold(created.getFullName())
        );
        input.pause();
    }

    private void updateAuthor() {
        int id = input.readInt("ID de l'auteur à modifier");
        Author existing = authorService.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Auteur #" + id + " introuvable."));
        String lastName = input.readWithDefault("Nom", existing.getLastName());
        String firstName = input.readWithDefault("Prénom", existing.getFirstName());
        String nationality = input.readWithDefault("Nationalité", existing.getNationality());
        Author updated = authorService.update(id, lastName, firstName, nationality);
        ConsoleTheme.printSuccessBox(
                "AUTEUR MODIFIÉ",
                "Auteur #" + updated.getId() + " : " + ConsoleTheme.bold(updated.getFullName())
        );
        input.pause();
    }

    private void deleteAuthor() {
        int id = input.readInt("ID de l'auteur à supprimer");
        if (!input.confirm("Confirmer la suppression de l'auteur #" + id)) {
            return;
        }
        authorService.delete(id);
        ConsoleTheme.printSuccessBox("AUTEUR SUPPRIMÉ", "L'auteur #" + id + " a été supprimé.");
        input.pause();
    }

    private void searchAuthor() {
        String keyword = input.readRequired("Mot-clé sur le nom (partiel, insensible à la casse)");
        List<Author> results = authorService.searchByLastName(keyword);
        ConsoleTheme.printHeader("RECHERCHE AUTEURS", "Mot-clé : \"" + keyword + "\" — " + results.size() + " résultat(s)");
        renderAuthorsTable(results);
        input.pause();
    }

    private void showAuthorBooks() {
        int id = input.readInt("ID de l'auteur");
        Author author = authorService.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Auteur #" + id + " introuvable."));
        List<Book> books = authorService.findBooksByAuthor(id);

        ConsoleTheme.printHeader("BIBLIOGRAPHIE — " + author.getFullName().toUpperCase(), books.size() + " livre(s)");
        TableRenderer table = new TableRenderer("ID", "TITRE", "ANNÉE", "CATÉGORIE", "STOCK");
        for (Book b : books) {
            table.addRow(
                    ConsoleTheme.bold(String.format("%02d", b.getId())),
                    ConsoleTheme.truncate(b.getTitle(), 30),
                    b.getPublicationYear() != null ? String.valueOf(b.getPublicationYear()) : "-",
                    ConsoleTheme.truncate(b.getCategoryLabel(), 18),
                    ConsoleTheme.stockBadge(b.getAvailableCopies(), b.getTotalCopies())
            );
        }
        table.print();
        input.pause();
    }
}
