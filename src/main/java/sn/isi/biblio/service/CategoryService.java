package sn.isi.biblio.service;

import sn.isi.biblio.dao.CategoryDao;
import sn.isi.biblio.dao.CategoryDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Category;

import java.util.List;
import java.util.Optional;

public class CategoryService {

    private final CategoryDao categoryDao;

    public CategoryService() {
        this(new CategoryDaoImpl());
    }

    public CategoryService(CategoryDao categoryDao) {
        this.categoryDao = categoryDao;
    }

    public Category create(String label) {
        String cleanLabel = validateLabel(label);
        if (categoryDao.findByLabel(cleanLabel).isPresent()) {
            throw new BusinessRuleException("Une catégorie avec le libellé \"" + cleanLabel + "\" existe déjà.");
        }
        return categoryDao.save(new Category(cleanLabel));
    }

    public Category update(int id, String newLabel) {
        String cleanLabel = validateLabel(newLabel);
        Category existing = categoryDao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Catégorie #" + id + " introuvable."));

        Optional<Category> duplicate = categoryDao.findByLabel(cleanLabel);
        if (duplicate.isPresent() && !duplicate.get().getId().equals(id)) {
            throw new BusinessRuleException("Une autre catégorie porte déjà le libellé \"" + cleanLabel + "\".");
        }

        existing.setLabel(cleanLabel);
        categoryDao.update(existing);
        return existing;
    }

    public void delete(int id) {
        Category existing = categoryDao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Catégorie #" + id + " introuvable."));

        int bookCount = categoryDao.countBooksByCategoryId(id);
        if (bookCount > 0) {
            throw new BusinessRuleException(
                    "Impossible de supprimer la catégorie \"" + existing.getLabel()
                            + "\" : elle contient encore " + bookCount + " livre(s) rattaché(s).");
        }
        categoryDao.deleteById(id);
    }

    public List<Category> findAllWithBookCount() {
        return categoryDao.findAllWithBookCount();
    }

    public Optional<Category> findById(int id) {
        return categoryDao.findById(id);
    }

    private String validateLabel(String label) {
        if (label == null || label.isBlank()) {
            throw new BusinessRuleException("Le libellé de la catégorie est obligatoire.");
        }
        String trimmed = label.trim();
        if (trimmed.length() > 100) {
            throw new BusinessRuleException("Le libellé ne doit pas dépasser 100 caractères.");
        }
        return trimmed;
    }
}
