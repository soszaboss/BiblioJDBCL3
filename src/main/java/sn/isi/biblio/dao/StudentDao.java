package sn.isi.biblio.dao;

import sn.isi.biblio.model.Student;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface StudentDao extends GenericDao<Student, Integer> {

    Optional<Student> findById(Connection cnx, int id) throws SQLException;

    Optional<Student> findByStudentNumber(String studentNumber);

    Optional<Student> findByEmail(String email);

    List<Student> searchByNumberOrName(String keyword);

    boolean hasActiveLoans(int studentId);
}
