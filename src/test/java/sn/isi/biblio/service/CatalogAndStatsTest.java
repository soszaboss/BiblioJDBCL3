package sn.isi.biblio.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import sn.isi.biblio.TestDatabaseHelper;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;
import sn.isi.biblio.model.stats.BookStat;
import sn.isi.biblio.model.stats.CategoryStat;
import sn.isi.biblio.model.stats.OccupancyStat;
import sn.isi.biblio.model.stats.StudentStat;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CatalogAndStatsTest {

    private CategoryService categoryService;
    private AuthorService authorService;
    private BookService bookService;
    private StatisticsService statisticsService;

    @BeforeEach
    void setUp() throws Exception {
        TestDatabaseHelper.initFreshDatabase();
        this.categoryService = new CategoryService();
        this.authorService = new AuthorService();
        this.bookService = new BookService();
        this.statisticsService = new StatisticsService();
    }

    @Test
    @DisplayName("Catégories : refus de suppression si la catégorie contient des livres")
    void categoryDelete_withBooks_throwsBusinessRuleException() {
        BusinessRuleException ex = assertThrows(
                BusinessRuleException.class,
                () -> categoryService.delete(1)
        );
        assertTrue(ex.getMessage().contains("livre(s)"));
    }

    @Test
    @DisplayName("Catégories : création, unicité du libellé et suppression d'une catégorie vide")
    void categoryCrud_emptyCategory_succeeds() {
        Category created = categoryService.create("Philosophie");
        assertNotNull(created.getId());

        assertThrows(BusinessRuleException.class, () -> categoryService.create("philosophie"));

        categoryService.delete(created.getId());
        assertTrue(categoryService.findById(created.getId()).isEmpty());
    }

    @Test
    @DisplayName("Auteurs : recherche partielle insensible à la casse")
    void authorSearch_caseInsensitivePartial_returnsMatches() {
        List<Author> results = authorService.searchByLastName("diop");
        assertEquals(2, results.size());
    }

    @Test
    @DisplayName("Livres : pagination 10 par page (LIMIT/OFFSET) et détail par JOIN")
    void bookPagination_andJoinDetail_workCorrectly() {
        assertEquals(30, bookService.countAll());
        assertEquals(3, bookService.getTotalPages(10));
        assertEquals(10, bookService.findPage(1, 10).size());
        assertEquals(10, bookService.findPage(2, 10).size());
        assertEquals(10, bookService.findPage(3, 10).size());

        Book detail = bookService.findById(1).orElseThrow();
        assertEquals("Informatique", detail.getCategoryLabel());
        assertEquals("Robert C. Martin", detail.getAuthorFullName());
    }

    @Test
    @DisplayName("Livres : suppression refusée si un emprunt est en cours")
    void bookDelete_withActiveLoan_throwsBusinessRuleException() {
        assertThrows(BusinessRuleException.class, () -> bookService.delete(1));
    }

    @Test
    @DisplayName("Statistiques SQL : Top 5 livres, catégories, étudiants et taux d'occupation")
    void statisticsSql_returnsConsistentAggregations() {
        List<BookStat> topBooks = statisticsService.getTop5MostBorrowedBooks();
        List<CategoryStat> byCat = statisticsService.getLoanCountByCategory();
        List<StudentStat> topStudents = statisticsService.getTop5MostActiveStudents();
        OccupancyStat occ = statisticsService.getOccupancyStat();

        assertEquals(5, topBooks.size());
        assertEquals("Clean Code", topBooks.get(0).title());
        assertEquals(6, byCat.size());
        assertEquals(5, topStudents.size());
        assertEquals(30, occ.totalTitles());
        assertEquals(12, occ.borrowedCopies());
        assertTrue(occ.occupancyRate() > 0.0);
    }
}
