import java.io.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;

public class LibraryBookTracker {
    private static int validRecords = 0;
    private static int searchResults = 0;
    private static int booksAdded = 0;
    private static int errors = 0;

    public static void main(String[] args) {
        File catalogFile = null;
        try {
            checkArguments(args);
            catalogFile = checkOrCreateFile(args[0]);
            List<Book> books = readCatalog(catalogFile);

            String operation = args[1];

            if (operation.contains(":")) { // Add new book
                addBook(operation, books, catalogFile);
            } else if (Pattern.matches("\\d{13}", operation)) { // ISBN search
                searchByISBN(operation, books);
            } else { // Title search
                searchByTitle(operation, books);
            }
        } catch (BookCatalogException e) {
            errors++;
            if (catalogFile != null) {
                logError(args.length > 1 ? args[1] : "", e, catalogFile);
            }
        } catch (IOException e) {
            System.err.println("IO Error: " + e.getMessage());
        } finally {
            printStatistics();
            System.out.println("Thank you for using the Library Book Tracker.");
        }
    }

    private static void checkArguments(String[] args) throws InsufficientArgumentsException, InvalidFileNameException {
        if (args.length < 2) {
            throw new InsufficientArgumentsException("At least 2 arguments required");
        }
        if (!args[0].endsWith(".txt")) {
            throw new InvalidFileNameException("First argument must end with .txt");
        }
    }

    private static File checkOrCreateFile(String path) throws IOException {
        File file = new File(path);
        if (!file.exists()) {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            file.createNewFile();
        }
        return file;
    }

    private static List<Book> readCatalog(File catalogFile) {
        List<Book> books = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(catalogFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                try {
                    String[] parts = line.split(":");
                    if (parts.length != 4) {
                        throw new InvalidBookEntryException("Incorrect number of fields");
                    }
                    Book book = new Book(parts[0], parts[1], parts[2], Integer.parseInt(parts[3]));
                    books.add(book);
                    validRecords++;
                } catch (BookCatalogException | NumberFormatException e) {
                    errors++;
                    logError(line, e, catalogFile);
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to read catalog: " + e.getMessage());
        }
        return books;
    }

    private static void addBook(String record, List<Book> books, File catalogFile) {
        try {
            String[] parts = record.split(":");
            if (parts.length != 4) throw new InvalidBookEntryException("Incorrect number of fields for new book");

            Book newBook = new Book(parts[0], parts[1], parts[2], Integer.parseInt(parts[3]));
            books.add(newBook);
            books.sort(Comparator.comparing(Book::getTitle, String.CASE_INSENSITIVE_ORDER));
            try (PrintWriter pw = new PrintWriter(new FileWriter(catalogFile))) {
                for (Book b : books) {
                    pw.printf("%s:%s:%s:%d%n", b.getTitle(), b.getAuthor(), b.getIsbn(), b.getCopies());
                }
            }
            booksAdded++;
            System.out.printf("%-30s %-20s %-15s %5s\n", "Title", "Author", "ISBN", "Copies");
            System.out.println(newBook);
        } catch (BookCatalogException | IOException e) {
            errors++;
            logError(record, e, catalogFile);
        }
    }

    private static void searchByISBN(String isbn, List<Book> books) throws DuplicateISBNException {
        List<Book> results = new ArrayList<>();
        for (Book b : books) {
            if (b.getIsbn().equals(isbn)) results.add(b);
        }
        if (results.size() > 1) throw new DuplicateISBNException("More than one book with same ISBN");
        searchResults = results.size();
        if (!results.isEmpty()) {
            System.out.printf("%-30s %-20s %-15s %5s\n", "Title", "Author", "ISBN", "Copies");
            System.out.println(results.get(0));
        }
    }

    private static void searchByTitle(String keyword, List<Book> books) {
        List<Book> results = new ArrayList<>();
        for (Book b : books) {
            if (b.getTitle().toLowerCase().contains(keyword.toLowerCase())) results.add(b);
        }
        searchResults = results.size();
        if (!results.isEmpty()) {
            System.out.printf("%-30s %-20s %-15s %5s\n", "Title", "Author", "ISBN", "Copies");
            for (Book b : results) System.out.println(b);
        }
    }

    private static void logError(String offendingText, Exception e, File catalogFile) {
        File logFile = new File(catalogFile.getParent(), "errors.log");
        try (PrintWriter pw = new PrintWriter(new FileWriter(logFile, true))) {
            pw.printf("[%s] INVALID LINE: \"%s\" - %s: %s%n",
                    LocalDateTime.now(), offendingText, e.getClass().getSimpleName(), e.getMessage());
        } catch (IOException ioEx) {
            System.err.println("Failed to write to log file: " + ioEx.getMessage());
        }
    }

    private static void printStatistics() {
        System.out.println("Valid records processed: " + validRecords);
        System.out.println("Search results: " + searchResults);
        System.out.println("Books added: " + booksAdded);
        System.out.println("Errors encountered: " + errors);
    }
}
