import java.time.LocalDate;

/**
 * Represents an Issue Record in the Library Management System.
 * Demonstrates:
 * 1. Encapsulation: Private fields with constructor validation and controlled state mutation.
 * 2. Object References (Composition/Association): Holds direct references to existing Student
 *    and Book objects rather than duplicating flat strings.
 * 3. Domain Logic: Calculates dynamic status (Issued, Overdue, Returned) based on dates.
 */
public class IssueRecord {

    // Private fields - Encapsulation
    private final String issueId;
    private final Student student; // Reference to Student domain entity
    private final Book book;       // Reference to Book domain entity
    private final String issueDate;
    private final String expectedReturnDate;
    private String actualReturnDate;
    private boolean returned;

    /**
     * Parameterized constructor initializing an active issue record.
     *
     * @param issueId            Unique issue transaction identifier.
     * @param student            Reference to the borrowing Student.
     * @param book               Reference to the borrowed Book.
     * @param issueDate          Date when the book is borrowed (YYYY-MM-DD).
     * @param expectedReturnDate Scheduled due date for return (YYYY-MM-DD).
     */
    public IssueRecord(String issueId, Student student, Book book, String issueDate, String expectedReturnDate) {
        if (issueId == null || issueId.trim().isEmpty()) {
            throw new IllegalArgumentException("Issue ID cannot be empty.");
        }
        if (student == null) {
            throw new IllegalArgumentException("Student reference cannot be null.");
        }
        if (book == null) {
            throw new IllegalArgumentException("Book reference cannot be null.");
        }
        if (issueDate == null || issueDate.trim().isEmpty()) {
            throw new IllegalArgumentException("Issue date cannot be empty.");
        }
        if (expectedReturnDate == null || expectedReturnDate.trim().isEmpty()) {
            throw new IllegalArgumentException("Expected return date cannot be empty.");
        }

        this.issueId = issueId.trim();
        this.student = student;
        this.book = book;
        this.issueDate = issueDate.trim();
        this.expectedReturnDate = expectedReturnDate.trim();
        this.actualReturnDate = null;
        this.returned = false;
    }

    // --- Getters ---

    public String getIssueId() {
        return issueId;
    }

    public Student getStudent() {
        return student;
    }

    public Book getBook() {
        return book;
    }

    public String getIssueDate() {
        return issueDate;
    }

    public String getExpectedReturnDate() {
        return expectedReturnDate;
    }

    public String getActualReturnDate() {
        return actualReturnDate;
    }

    public boolean isReturned() {
        return returned;
    }

    /**
     * Marks this issue record as returned.
     *
     * @param returnDate Date when the book was returned (YYYY-MM-DD).
     */
    public void markReturned(String returnDate) {
        if (this.returned) {
            throw new IllegalStateException("This book has already been marked as returned.");
        }
        if (returnDate == null || returnDate.trim().isEmpty()) {
            this.actualReturnDate = LocalDate.now().toString();
        } else {
            this.actualReturnDate = returnDate.trim();
        }
        this.returned = true;
    }

    /**
     * Checks if the active issue is overdue based on current date.
     * If the book has already been returned, it is NOT overdue.
     *
     * @return true if unreturned and today is past expectedReturnDate; false otherwise.
     */
    public boolean isOverdue() {
        if (returned) {
            return false;
        }
        try {
            LocalDate due = LocalDate.parse(expectedReturnDate);
            LocalDate today = LocalDate.now();
            return today.isAfter(due);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Returns the human-readable status: "Returned", "Overdue", or "Issued".
     *
     * @return Status string.
     */
    public String getStatus() {
        if (returned) {
            return "Returned";
        }
        if (isOverdue()) {
            return "Overdue";
        }
        return "Issued";
    }

    /**
     * Converts this IssueRecord to a JSON object string.
     * Uses object references to pull student and book metadata dynamically.
     *
     * @return JSON string representation.
     */
    public String toJson() {
        return "{"
                + "\"issueId\":\"" + escapeJson(issueId) + "\","
                + "\"studentId\":\"" + escapeJson(student.getId()) + "\","
                + "\"studentName\":\"" + escapeJson(student.getName()) + "\","
                + "\"bookId\":\"" + escapeJson(book.getId()) + "\","
                + "\"bookTitle\":\"" + escapeJson(book.getTitle()) + "\","
                + "\"issueDate\":\"" + escapeJson(issueDate) + "\","
                + "\"expectedReturnDate\":\"" + escapeJson(expectedReturnDate) + "\","
                + "\"actualReturnDate\":" + (actualReturnDate == null ? "null" : "\"" + escapeJson(actualReturnDate) + "\"") + ","
                + "\"returned\":" + returned + ","
                + "\"status\":\"" + getStatus() + "\""
                + "}";
    }

    private String escapeJson(String input) {
        if (input == null) return "";
        return input.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
    }

    @Override
    public String toString() {
        return "IssueRecord[ID=" + issueId + ", Student=" + student.getName()
                + " (" + student.getId() + "), Book=\"" + book.getTitle()
                + "\" (" + book.getId() + "), Status=" + getStatus() + "]";
    }
}
