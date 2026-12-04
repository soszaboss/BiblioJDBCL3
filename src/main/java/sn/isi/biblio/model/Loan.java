package sn.isi.biblio.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Loan {

    private Integer id;
    private int studentId;
    private int bookId;
    private LocalDate loanDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private int penalty;

    // Champs enrichis par JOIN
    private String studentNumber;
    private String studentFullName;
    private String bookTitle;
    private String bookIsbn;

    public Loan() {
    }

    public Loan(int studentId, int bookId) {
        this.studentId = studentId;
        this.bookId = bookId;
        this.loanDate = LocalDate.now();
        this.dueDate = this.loanDate.plusDays(14);
        this.penalty = 0;
    }

    public Loan(int studentId, int bookId, LocalDate loanDate, LocalDate dueDate) {
        this.studentId = studentId;
        this.bookId = bookId;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.penalty = 0;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public void setLoanDate(LocalDate loanDate) {
        this.loanDate = loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public int getPenalty() {
        return penalty;
    }

    public void setPenalty(int penalty) {
        this.penalty = penalty;
    }

    public String getStudentNumber() {
        return studentNumber;
    }

    public void setStudentNumber(String studentNumber) {
        this.studentNumber = studentNumber;
    }

    public String getStudentFullName() {
        return studentFullName;
    }

    public void setStudentFullName(String studentFullName) {
        this.studentFullName = studentFullName;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public String getBookIsbn() {
        return bookIsbn;
    }

    public void setBookIsbn(String bookIsbn) {
        this.bookIsbn = bookIsbn;
    }

    public boolean isActive() {
        return returnDate == null;
    }

    public boolean isOverdue() {
        return returnDate == null && dueDate != null && dueDate.isBefore(LocalDate.now());
    }

    public long getOverdueDays() {
        if (dueDate == null) {
            return 0;
        }
        LocalDate reference = returnDate != null ? returnDate : LocalDate.now();
        long days = ChronoUnit.DAYS.between(dueDate, reference);
        return Math.max(0, days);
    }

    @Override
    public String toString() {
        return "Loan{id=" + id + ", studentId=" + studentId + ", bookId=" + bookId
                + ", loanDate=" + loanDate + ", dueDate=" + dueDate
                + ", returnDate=" + returnDate + ", penalty=" + penalty + "}";
    }
}
