package sn.isi.biblio.dao;

import sn.isi.biblio.model.Loan;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LoanDao extends GenericDao<Loan, Integer> {

    Loan save(Connection cnx, Loan entity) throws SQLException;

    Optional<Loan> findById(Connection cnx, int id) throws SQLException;

    List<Loan> findByStudentId(int studentId);

    List<Loan> findActiveLoans();

    List<Loan> findOverdueLoans();

    int countActiveByStudentId(Connection cnx, int studentId) throws SQLException;

    int countOverdueByStudentId(Connection cnx, int studentId) throws SQLException;

    boolean markReturned(Connection cnx, int loanId, LocalDate returnDate, int penalty) throws SQLException;
}
