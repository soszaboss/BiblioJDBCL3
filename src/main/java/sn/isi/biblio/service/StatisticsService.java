package sn.isi.biblio.service;

import sn.isi.biblio.dao.StatisticsDao;
import sn.isi.biblio.dao.StatisticsDaoImpl;
import sn.isi.biblio.model.stats.BookStat;
import sn.isi.biblio.model.stats.CategoryStat;
import sn.isi.biblio.model.stats.OccupancyStat;
import sn.isi.biblio.model.stats.StudentStat;

import java.util.List;

public class StatisticsService {

    private final StatisticsDao statisticsDao;

    public StatisticsService() {
        this(new StatisticsDaoImpl());
    }

    public StatisticsService(StatisticsDao statisticsDao) {
        this.statisticsDao = statisticsDao;
    }

    public List<BookStat> getTop5MostBorrowedBooks() {
        return statisticsDao.findTop5MostBorrowedBooks();
    }

    public List<CategoryStat> getLoanCountByCategory() {
        return statisticsDao.findLoanCountByCategory();
    }

    public List<StudentStat> getTop5MostActiveStudents() {
        return statisticsDao.findTop5MostActiveStudents();
    }

    public OccupancyStat getOccupancyStat() {
        return statisticsDao.getOccupancyStat();
    }

    public int countActiveLoans() {
        return statisticsDao.countActiveLoans();
    }

    public int countOverdueLoans() {
        return statisticsDao.countOverdueLoans();
    }
}
