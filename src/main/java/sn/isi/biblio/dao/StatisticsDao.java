package sn.isi.biblio.dao;

import sn.isi.biblio.model.stats.BookStat;
import sn.isi.biblio.model.stats.CategoryStat;
import sn.isi.biblio.model.stats.OccupancyStat;
import sn.isi.biblio.model.stats.StudentStat;

import java.util.List;

public interface StatisticsDao {

    List<BookStat> findTop5MostBorrowedBooks();

    List<CategoryStat> findLoanCountByCategory();

    List<StudentStat> findTop5MostActiveStudents();

    OccupancyStat getOccupancyStat();

    int countActiveLoans();

    int countOverdueLoans();
}
