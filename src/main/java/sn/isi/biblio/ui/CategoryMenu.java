package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Category;
import sn.isi.biblio.service.CategoryService;

import java.util.List;

public class CategoryMenu {

    private final InputHelper input;
    private final CategoryService categoryService;

    public CategoryMenu(InputHelper input, CategoryService categoryService) {
        this.input = input;
        this.categoryService = categoryService;
    }

    public void show() {
        boolean back = false;
        while (!back) {
            List<Category> categories = categoryService.findAllWithBookCount();
            ConsoleTheme.printHeader("MODULE 1 — CATÉGORIES", categories.size() + " catégorie(s)");
            renderCategoriesTable(categories);

            System.out.println();
            System.out.println("  " + ConsoleTheme.primary("[1]") + " Ajouter   "
                    + ConsoleTheme.primary("[2]") + " Modifier   "
                    + ConsoleTheme.primary("[3]") + " Supprimer   "
                    + ConsoleTheme.muted("[0] Retour"));
            System.out.println();

            String choice = input.readLine("Action [1-3, 0 pour retour]");
            try {
                switch (choice) {
                    case "1" -> addCategory();
                    case "2" -> updateCategory();
                    case "3" -> deleteCategory();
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

    private void renderCategoriesTable(List<Category> categories) {
        int totalBooks = categories.stream().mapToInt(Category::getBookCount).sum();
        TableRenderer table = new TableRenderer("ID", "LIBELLÉ", "LIVRES", "RÉPARTITION DU FONDS");
        for (Category cat : categories) {
            int pct = totalBooks == 0 ? 0 : (int) Math.round((cat.getBookCount() * 100.0) / totalBooks);
            String bar = ConsoleTheme.progressBar(cat.getBookCount(), Math.max(1, totalBooks), 24)
                    + "  " + String.format("%2d%%", pct);
            table.addRow(
                    ConsoleTheme.bold(String.format("%02d", cat.getId())),
                    ConsoleTheme.truncate(cat.getLabel(), 26),
                    ConsoleTheme.primary(String.format("%3d", cat.getBookCount())),
                    bar
            );
        }
        table.print();
    }

    private void addCategory() {
        String label = input.readRequired("Libellé de la nouvelle catégorie");
        Category created = categoryService.create(label);
        ConsoleTheme.printSuccessBox(
                "CATÉGORIE AJOUTÉE",
                "Catégorie #" + created.getId() + " : " + ConsoleTheme.bold(created.getLabel())
        );
        input.pause();
    }

    private void updateCategory() {
        int id = input.readInt("ID de la catégorie à modifier");
        Category existing = categoryService.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Catégorie #" + id + " introuvable."));
        String newLabel = input.readWithDefault("Nouveau libellé", existing.getLabel());
        Category updated = categoryService.update(id, newLabel);
        ConsoleTheme.printSuccessBox(
                "CATÉGORIE MODIFIÉE",
                "Catégorie #" + updated.getId() + " renommée en " + ConsoleTheme.bold(updated.getLabel())
        );
        input.pause();
    }

    private void deleteCategory() {
        int id = input.readInt("ID de la catégorie à supprimer");
        if (!input.confirm("Confirmer la suppression de la catégorie #" + id)) {
            return;
        }
        categoryService.delete(id);
        ConsoleTheme.printSuccessBox("CATÉGORIE SUPPRIMÉE", "La catégorie #" + id + " a été supprimée.");
        input.pause();
    }
}
