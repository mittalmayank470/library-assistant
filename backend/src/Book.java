/**
 * Represents a Book in the library.
 * Demonstrates:
 * 1. Encapsulation: All fields are private, initialized via constructor,
 *    and accessed or modified only through validated methods.
 * 2. Abstraction: Implements the Borrowable interface.
 */
public class Book implements Borrowable {

    // Private fields - Encapsulation (data hiding)
    private String id;
    private String title;
    private String author;
    private int totalQuantity;
    private int availableQuantity;

    /**
     * Parameterized constructor to initialize a Book with validation.
     *
     * @param id            Unique identifier for the book.
     * @param title         Title of the book (cannot be empty).
     * @param author        Author of the book (cannot be empty).
     * @param totalQuantity Total copies available (must be a positive integer).
     * @throws IllegalArgumentException if any field is invalid.
     */
    public Book(String id, String title, String author, int totalQuantity) {
        validateId(id);
        validateStringField(title, "Book title");
        validateStringField(author, "Author name");
        validateTotalQuantity(totalQuantity);

        this.id = id.trim();
        this.title = title.trim();
        this.author = author.trim();
        this.totalQuantity = totalQuantity;
        // Initially, available quantity equals total quantity
        this.availableQuantity = totalQuantity;
    }

    // --- Validation Methods (Protecting Object State) ---

    private void validateId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Book ID cannot be empty.");
        }
        String cleanId = id.trim();
        // Check if ID is numeric and negative (e.g. "-5")
        if (cleanId.startsWith("-")) {
            throw new IllegalArgumentException("Book ID cannot be negative.");
        }
    }

    private void validateStringField(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
    }

    private void validateTotalQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Total quantity must be a positive integer greater than zero.");
        }
    }

    // --- Getters (Controlled Read Access) ---

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    // --- Setters / Mutators with Validation ---

    /**
     * Updates the available quantity with boundary validation.
     *
     * @param availableQuantity New available quantity.
     * @throws IllegalArgumentException if quantity is negative or exceeds total quantity.
     */
    public void setAvailableQuantity(int availableQuantity) {
        if (availableQuantity < 0) {
            throw new IllegalArgumentException("Available quantity cannot be negative.");
        }
        if (availableQuantity > this.totalQuantity) {
            throw new IllegalArgumentException("Available quantity cannot exceed total quantity.");
        }
        this.availableQuantity = availableQuantity;
    }

    // --- Implementation of Borrowable Interface (Abstraction) ---

    @Override
    public boolean isAvailable() {
        return availableQuantity > 0;
    }

    @Override
    public boolean borrowItem() {
        if (isAvailable()) {
            availableQuantity--;
            return true;
        }
        return false;
    }

    @Override
    public boolean returnItem() {
        if (availableQuantity < totalQuantity) {
            availableQuantity++;
            return true;
        }
        return false;
    }

    // --- Helper to convert Book to JSON without external libraries ---

    /**
     * Formats this Book object as a JSON string.
     *
     * @return JSON representation of the book.
     */
    public String toJson() {
        return "{"
                + "\"id\":\"" + escapeJson(id) + "\","
                + "\"title\":\"" + escapeJson(title) + "\","
                + "\"author\":\"" + escapeJson(author) + "\","
                + "\"totalQuantity\":" + totalQuantity + ","
                + "\"availableQuantity\":" + availableQuantity
                + "}";
    }

    private String escapeJson(String input) {
        if (input == null) return "";
        return input.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\b", "\\b")
                    .replace("\f", "\\f")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
    }

    @Override
    public String toString() {
        return "Book[ID=" + id + ", Title=\"" + title + "\", Author=\"" + author
                + "\", Total=" + totalQuantity + ", Available=" + availableQuantity + "]";
    }
}
