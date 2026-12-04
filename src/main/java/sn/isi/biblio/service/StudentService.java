package sn.isi.biblio.service;

import sn.isi.biblio.dao.LoanDao;
import sn.isi.biblio.dao.LoanDaoImpl;
import sn.isi.biblio.dao.StudentDao;
import sn.isi.biblio.dao.StudentDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public class StudentService {

    private static final Set<String> VALID_LEVELS = Set.of("L1", "L2", "L3", "M1", "M2");

    private final StudentDao studentDao;
    private final LoanDao loanDao;

    public StudentService() {
        this(new StudentDaoImpl(), new LoanDaoImpl());
    }

    public StudentService(StudentDao studentDao, LoanDao loanDao) {
        this.studentDao = studentDao;
        this.loanDao = loanDao;
    }

    public Student create(Student student) {
        validateStudent(student, null);
        return studentDao.save(student);
    }

    public Student update(Student student) {
        if (student.getId() == null) {
            throw new BusinessRuleException("L'identifiant de l'étudiant est obligatoire.");
        }
        studentDao.findById(student.getId())
                .orElseThrow(() -> new BusinessRuleException("Étudiant #" + student.getId() + " introuvable."));
        validateStudent(student, student.getId());
        studentDao.update(student);
        return student;
    }

    public void delete(int id) {
        Student existing = studentDao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Étudiant #" + id + " introuvable."));

        if (studentDao.hasActiveLoans(id)) {
            throw new BusinessRuleException(
                    "Impossible de supprimer l'étudiant \"" + existing.getFullName()
                            + "\" : il possède encore des emprunts en cours.");
        }
        studentDao.deleteById(id);
    }

    public List<Student> findAll() {
        return studentDao.findAll();
    }

    public Optional<Student> findById(int id) {
        return studentDao.findById(id);
    }

    public List<Student> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return studentDao.findAll();
        }
        return studentDao.searchByNumberOrName(keyword.trim());
    }

    public List<Loan> findLoanHistory(int studentId) {
        studentDao.findById(studentId)
                .orElseThrow(() -> new BusinessRuleException("Étudiant #" + studentId + " introuvable."));
        return loanDao.findByStudentId(studentId);
    }

    private void validateStudent(Student student, Integer currentId) {
        if (student.getStudentNumber() == null || student.getStudentNumber().isBlank()) {
            throw new BusinessRuleException("Le matricule est obligatoire.");
        }
        student.setStudentNumber(student.getStudentNumber().trim());

        Optional<Student> dupNumber = studentDao.findByStudentNumber(student.getStudentNumber());
        if (dupNumber.isPresent() && !dupNumber.get().getId().equals(currentId)) {
            throw new BusinessRuleException("Un étudiant avec le matricule \"" + student.getStudentNumber() + "\" existe déjà.");
        }

        if (student.getLastName() == null || student.getLastName().isBlank()) {
            throw new BusinessRuleException("Le nom de l'étudiant est obligatoire.");
        }
        student.setLastName(student.getLastName().trim());

        if (student.getFirstName() == null || student.getFirstName().isBlank()) {
            throw new BusinessRuleException("Le prénom de l'étudiant est obligatoire.");
        }
        student.setFirstName(student.getFirstName().trim());

        if (student.getEmail() == null || student.getEmail().isBlank() || !student.getEmail().contains("@")) {
            throw new BusinessRuleException("Une adresse email valide est obligatoire.");
        }
        student.setEmail(student.getEmail().trim().toLowerCase());

        Optional<Student> dupEmail = studentDao.findByEmail(student.getEmail());
        if (dupEmail.isPresent() && !dupEmail.get().getId().equals(currentId)) {
            throw new BusinessRuleException("L'adresse email \"" + student.getEmail() + "\" est déjà utilisée.");
        }

        if (student.getLevel() == null || !VALID_LEVELS.contains(student.getLevel().trim().toUpperCase())) {
            throw new BusinessRuleException("Le niveau doit être parmi : L1, L2, L3, M1, M2.");
        }
        student.setLevel(student.getLevel().trim().toUpperCase());

        if (student.getProgram() != null) {
            student.setProgram(student.getProgram().trim());
        }
    }
}
