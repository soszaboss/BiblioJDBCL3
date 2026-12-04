package sn.isi.biblio.dao;

import sn.isi.biblio.model.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryDao extends GenericDao<Category, Integer> {

    Optional<Category> findByLabel(String label);

    List<Category> findAllWithBookCount();

    int countBooksByCategoryId(int categoryId);
}
