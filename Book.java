import java.util.regex.Pattern;

public class Book {
    private String title;
    private String author;
    private String isbn;
    private int copies;

    public Book(String title, String author, String isbn, int copies) throws InvalidBookEntryException, InvalidISBNException {
        if (title == null || title.trim().isEmpty()) throw new InvalidBookEntryException("Title is empty");
        if (author == null || author.trim().isEmpty()) throw new InvalidBookEntryException("Author is empty");
        if (!Pattern.matches("\\d{13}", isbn)) throw new InvalidISBNException("ISBN must be exactly 13 digits");
        if (copies <= 0) throw new InvalidBookEntryException("Copies must be a positive integer");

        this.title = title.trim();
        this.author = author.trim();
        this.isbn = isbn;
        this.copies = copies;
    }

    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getIsbn() { return isbn; }
    public int getCopies() { return copies; }

    @Override
    public String toString() {
        return String.format("%-30s %-20s %-15s %5d", title, author, isbn, copies);
    }
}
