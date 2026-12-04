package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;
import sn.isi.biblio.service.StudentService;

import java.util.List;

public class StudentMenu {

    private final InputHelper input;
    private final StudentService studentService;

    public StudentMenu(InputHelper input, StudentService studentService) {
        this.input = input;
        this.studentService = studentService;
    }

    public void show() {
        boolean back = false;
        while (!back) {
            List<Student> students = studentService.findAll();
            ConsoleTheme.printHeader("MODULE 4 — ÉTUDIANTS", students.size() + " inscrit(s) (L1 à M2)");
            renderStudentsTable(students);

            System.out.println();
            System.out.println("  " + ConsoleTheme.primary("[1]") + " Ajouter   "
                    + ConsoleTheme.primary("[2]") + " Modifier   "
                    + ConsoleTheme.primary("[3]") + " Supprimer   "
                    + ConsoleTheme.primary("[4]") + " Rechercher   "
                    + ConsoleTheme.primary("[5]") + " Historique emprunts   "
                    + ConsoleTheme.muted("[0] Retour"));
            System.out.println();

            String choice = input.readLine("Action [1-5, 0 pour retour]");
            try {
                switch (choice) {
                    case "1" -> addStudent();
                    case "2" -> updateStudent();
                    case "3" -> deleteStudent();
                    case "4" -> searchStudents();
                    case "5" -> showLoanHistory();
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

    private void renderStudentsTable(List<Student> students) {
        TableRenderer table = new TableRenderer("ID", "MATRICULE", "NOM COMPLET", "EMAIL", "FILIÈRE", "NIV");
        for (Student s : students) {
            table.addRow(
                    ConsoleTheme.bold(String.format("%02d", s.getId())),
                    ConsoleTheme.bold(ConsoleTheme.truncate(s.getStudentNumber(), 13)),
                    ConsoleTheme.truncate(s.getFullName(), 20),
                    ConsoleTheme.truncate(s.getEmail(), 24),
                    ConsoleTheme.truncate(s.getProgram() != null ? s.getProgram() : "-", 14),
                    ConsoleTheme.primary(s.getLevel())
            );
        }
        table.print();
    }

    private void addStudent() {
        ConsoleTheme.printHeader("INSCRIPTION ÉTUDIANT", "Nouveau dossier");
        String number = input.readRequired("Matricule (ex: ISI-2026-016)");
        String lastName = input.readRequired("Nom");
        String firstName = input.readRequired("Prénom");
        String email = input.readRequired("Email");
        String program = input.readLine("Filière [optionnel]");
        String level = input.readLevel("Niveau", null);

        Student saved = studentService.create(new Student(
                number, lastName, firstName, email,
                program.isEmpty() ? null : program, level
        ));
        ConsoleTheme.printSuccessBox(
                "ÉTUDIANT ENREGISTRÉ",
                "Étudiant #" + saved.getId() + " : " + ConsoleTheme.bold(saved.getFullName())
                        + " (" + saved.getStudentNumber() + " — " + saved.getLevel() + ")"
        );
        input.pause();
    }

    private void updateStudent() {
        int id = input.readInt("ID de l'étudiant à modifier");
        Student existing = studentService.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Étudiant #" + id + " introuvable."));

        existing.setStudentNumber(input.readWithDefault("Matricule", existing.getStudentNumber()));
        existing.setLastName(input.readWithDefault("Nom", existing.getLastName()));
        existing.setFirstName(input.readWithDefault("Prénom", existing.getFirstName()));
        existing.setEmail(input.readWithDefault("Email", existing.getEmail()));
        existing.setProgram(input.readWithDefault("Filière", existing.getProgram()));
        existing.setLevel(input.readLevel("Niveau", existing.getLevel()));

        Student updated = studentService.update(existing);
        ConsoleTheme.printSuccessBox(
                "ÉTUDIANT MODIFIÉ",
                "Étudiant #" + updated.getId() + " mis à jour : " + ConsoleTheme.bold(updated.getFullName())
        );
        input.pause();
    }

    private void deleteStudent() {
        int id = input.readInt("ID de l'étudiant à supprimer");
        if (!input.confirm("Confirmer la suppression de l'étudiant #" + id)) {
            return;
        }
        studentService.delete(id);
        ConsoleTheme.printSuccessBox("ÉTUDIANT SUPPRIMÉ", "L'étudiant #" + id + " a été supprimé.");
        input.pause();
    }

    private void searchStudents() {
        String keyword = input.readRequired("Matricule ou nom à rechercher");
        List<Student> results = studentService.search(keyword);
        ConsoleTheme.printHeader("RECHERCHE ÉTUDIANTS", "Mot-clé : \"" + keyword + "\" — " + results.size() + " résultat(s)");
        renderStudentsTable(results);
        input.pause();
    }

    private void showLoanHistory() {
        int id = input.readInt("ID de l'étudiant");
        Student student = studentService.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Étudiant #" + id + " introuvable."));
        List<Loan> history = studentService.findLoanHistory(id);

        ConsoleTheme.printHeader(
                "HISTORIQUE — " + student.getFullName().toUpperCase(),
                student.getStudentNumber() + " • " + history.size() + " emprunt(s)"
        );
        TableRenderer table = new TableRenderer("ID", "LIVRE", "EMPRUNT", "ÉCHÉANCE", "RETOUR", "STATUT / PÉNALITÉ");
        for (Loan l : history) {
            String status;
            if (!l.isActive()) {
                status = l.getPenalty() > 0
                        ? ConsoleTheme.warning("RENDU (" + l.getPenalty() + " FCFA)")
                        : ConsoleTheme.success("RENDU");
            } else if (l.isOverdue()) {
                status = ConsoleTheme.error("RETARD (+" + l.getOverdueDays() + "j)");
            } else {
                status = ConsoleTheme.primary("EN COURS");
            }

            table.addRow(
                    ConsoleTheme.bold("#" + l.getId()),
                    ConsoleTheme.truncate(l.getBookTitle(), 26),
                    String.valueOf(l.getLoanDate()),
                    String.valueOf(l.getDueDate()),
                    l.getReturnDate() != null ? String.valueOf(l.getReturnDate()) : "-",
                    status
            );
        }
        table.print();
        input.pause();
    }
}
