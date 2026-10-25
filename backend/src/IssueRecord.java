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

    // Late Fee & Payment Management State
    private boolean lateFeePaid;
    private int lateFeePaidAmount;
    private String lateFeePaidDate;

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
        this.lateFeePaid = false;
        this.lateFeePaidAmount = 0;
        this.lateFeePaidDate = null;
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

    public boolean isLateFeePaid() {
        return lateFeePaid;
    }

    public int getLateFeePaidAmount() {
        return lateFeePaidAmount;
    }

    public String getLateFeePaidDate() {
        return lateFeePaidDate;
    }

    public String getPaymentStatus() {
        return lateFeePaid ? "Paid" : "Pending";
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
        return calculateOverdueDays() > 0;
    }

    /**
     * Calculates overdue days accurately.
     * - For unreturned books: compares expectedReturnDate with currentDate (defaults to today).
     * - For returned books: compares expectedReturnDate with actualReturnDate.
     * - If returned on or before expected return date, or if not yet past due date: returns 0.
     * - Never allows negative overdue days.
     *
     * @return Number of overdue days (>= 0).
     */
    public int calculateOverdueDays() {
        return calculateOverdueDays(LocalDate.now());
    }

    /**
     * Calculates overdue days against a specified reference date.
     *
     * @param currentDate Reference date for unreturned books.
     * @return Number of overdue days (>= 0).
     */
    public int calculateOverdueDays(LocalDate currentDate) {
        try {
            LocalDate expected = LocalDate.parse(expectedReturnDate);
            LocalDate compareDate;
            if (returned && actualReturnDate != null && !actualReturnDate.trim().isEmpty()) {
                compareDate = LocalDate.parse(actualReturnDate);
            } else {
                compareDate = (currentDate != null) ? currentDate : LocalDate.now();
            }

            if (compareDate.isAfter(expected)) {
                long days = java.time.temporal.ChronoUnit.DAYS.between(expected, compareDate);
                return (int) Math.max(0, days);
            }
            return 0;
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Calculates late fee using the specified daily rate (Late Fee = Overdue Days × rate).
     * Never allows negative fee.
     *
     * @param dailyRate Fee charged per overdue day (defaults to 5).
     * @return Calculated fee amount in rupees (>= 0).
     */
    public int calculateLateFee(int dailyRate) {
        int days = calculateOverdueDays();
        if (days <= 0 || dailyRate <= 0) {
            return 0;
        }
        return days * dailyRate;
    }

    /**
     * Marks this record's late fee as paid.
     *
     * @param amount   Amount paid in rupees.
     * @param paidDate Date when payment was collected (defaults to today if null).
     * @throws IllegalStateException    if fee has already been marked as paid.
     * @throws IllegalArgumentException if amount is negative.
     */
    public void markLateFeePaid(int amount, String paidDate) {
        if (this.lateFeePaid) {
            throw new IllegalStateException("Late fee for Issue ID '" + issueId + "' has already been marked as paid.");
        }
        if (amount < 0) {
            throw new IllegalArgumentException("Paid amount cannot be negative.");
        }
        this.lateFeePaid = true;
        this.lateFeePaidAmount = amount;
        this.lateFeePaidDate = (paidDate == null || paidDate.trim().isEmpty())
                ? LocalDate.now().toString()
                : paidDate.trim();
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
     * Converts this IssueRecord to a JSON object string with default ₹5/day rate.
     *
     * @return JSON string representation.
     */
    public String toJson() {
        return toJson(5);
    }

    /**
     * Converts this IssueRecord to a JSON object string using specified daily late fee rate.
     *
     * @param dailyRate Late fee charged per overdue day.
     * @return JSON string representation.
     */
    public String toJson(int dailyRate) {
        int overdueDays = calculateOverdueDays();
        int effectiveFee = lateFeePaid ? lateFeePaidAmount : calculateLateFee(dailyRate);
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
                + "\"status\":\"" + getStatus() + "\","
                + "\"overdueDays\":" + overdueDays + ","
                + "\"lateFee\":" + effectiveFee + ","
                + "\"paidAmount\":" + lateFeePaidAmount + ","
                + "\"paymentStatus\":\"" + getPaymentStatus() + "\","
                + "\"paymentDate\":" + (lateFeePaidDate == null ? "null" : "\"" + escapeJson(lateFeePaidDate) + "\"")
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
