package sn.isi.biblio.model;

public class Category {

    private Integer id;
    private String label;
    private int bookCount; // Champ enrichi par requête JOIN/COUNT

    public Category() {
    }

    public Category(String label) {
        this.label = label;
    }

    public Category(Integer id, String label) {
        this.id = id;
        this.label = label;
    }

    public Category(Integer id, String label, int bookCount) {
        this.id = id;
        this.label = label;
        this.bookCount = bookCount;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public int getBookCount() {
        return bookCount;
    }

    public void setBookCount(int bookCount) {
        this.bookCount = bookCount;
    }

    @Override
    public String toString() {
        return "Category{id=" + id + ", label='" + label + "', bookCount=" + bookCount + "}";
    }
}
