import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Core business logic and in-memory storage for the Library Management System.
 *
 * Strict Compliance:
 * - Uses standard fixed-size Java arrays (Book[], Student[], IssueRecord[]) and integer counters.
 * - ZERO Java collections (no ArrayList, LinkedList, HashMap, HashSet, etc.).
 * - Encapsulates array access; never exposes mutable internal arrays directly.
 * - Handles duplicate checking, capacity limits, linear searches, and gap-free deletion.
 * - Manages students, book issues, and returns with full validation.
 */
public class Library {

    public static final int DEFAULT_BOOK_CAPACITY = 100;
    public static final int DEFAULT_STUDENT_CAPACITY = 100;
    public static final int DEFAULT_ISSUE_CAPACITY = 200;
    public static final int DEFAULT_LATE_FEE_PER_DAY = 5;

    // Private array-based storage - Encapsulation
    private final Book[] books;
    private final int bookCapacity;
    private int bookCount;

    private final Student[] students;
    private final int studentCapacity;
    private int studentCount;

    private final IssueRecord[] issues;
    private final int issueCapacity;
    private int issueCount;

    // Configurable daily late fee rate
    private int lateFeePerDay = DEFAULT_LATE_FEE_PER_DAY;

    /**
     * Default constructor using standard default capacities.
     */
    public Library() {
        this(DEFAULT_BOOK_CAPACITY, DEFAULT_STUDENT_CAPACITY, DEFAULT_ISSUE_CAPACITY);
    }

    /**
     * Parameterized constructor allowing custom book capacity.
     *
     * @param bookCapacity Maximum number of books.
     */
    public Library(int bookCapacity) {
        this(bookCapacity, DEFAULT_STUDENT_CAPACITY, DEFAULT_ISSUE_CAPACITY);
    }

    /**
     * Parameterized constructor for all array capacities.
     *
     * @param bookCapacity    Maximum number of books.
     * @param studentCapacity Maximum number of students.
     * @param issueCapacity   Maximum number of issue records.
     */
    public Library(int bookCapacity, int studentCapacity, int issueCapacity) {
        if (bookCapacity <= 0 || studentCapacity <= 0 || issueCapacity <= 0) {
            throw new IllegalArgumentException("Capacities must be greater than zero.");
        }
        this.bookCapacity = bookCapacity;
        this.books = new Book[bookCapacity];
        this.bookCount = 0;

        this.studentCapacity = studentCapacity;
        this.students = new Student[studentCapacity];
        this.studentCount = 0;

        this.issueCapacity = issueCapacity;
        this.issues = new IssueRecord[issueCapacity];
        this.issueCount = 0;
    }

    // =========================================================================
    // Book Management Operations
    // =========================================================================

    public synchronized int getCount() {
        return bookCount;
    }

    public synchronized int getCapacity() {
        return bookCapacity;
    }

    public synchronized boolean isFull() {
        return bookCount >= bookCapacity;
    }

    /**
     * Adds a new book to the library array.
     *
     * @param book Book to add.
     * @throws IllegalStateException    if the library is full.
     * @throws IllegalArgumentException if a book with the same ID already exists.
     */
    public synchronized void addBook(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Book cannot be null.");
        }

        // 1. Check array capacity
        if (isFull()) {
            throw new IllegalStateException("Library is full! Maximum capacity of " + bookCapacity + " books reached.");
        }

        // 2. Check for duplicate ID using a linear loop
        for (int i = 0; i < bookCount; i++) {
            if (books[i].getId().equalsIgnoreCase(book.getId())) {
                throw new IllegalArgumentException("A book with ID '" + book.getId() + "' already exists.");
            }
        }

        // 3. Insert into the next available index and increment counter
        books[bookCount] = book;
        bookCount++;
    }

    /**
     * Retrieves all stored books.
     * Returns a new array containing only active books up to bookCount,
     * ensuring internal array encapsulation.
     *
     * @return Array of active Book objects (length == bookCount).
     */
    public synchronized Book[] getAllBooks() {
        Book[] activeBooks = new Book[bookCount];
        for (int i = 0; i < bookCount; i++) {
            activeBooks[i] = books[i];
        }
        return activeBooks;
    }

    /**
     * Searches for a book by its unique ID.
     *
     * @param id The book ID to search for.
     * @return The matching Book, or null if not found.
     */
    public synchronized Book findById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        String searchId = id.trim();
        for (int i = 0; i < bookCount; i++) {
            if (books[i].getId().equalsIgnoreCase(searchId)) {
                return books[i];
            }
        }
        return null;
    }

    /**
     * Searches for books matching a title query (case-insensitive substring match).
     * Uses plain arrays without any collection classes.
     *
     * @param titleQuery The title string to search for.
     * @return Array of matching Book objects.
     */
    public synchronized Book[] findByTitle(String titleQuery) {
        if (titleQuery == null || titleQuery.trim().isEmpty()) {
            return new Book[0];
        }
        String query = titleQuery.trim().toLowerCase();

        // Pass 1: Count matching records to size the result array
        int matchCount = 0;
        for (int i = 0; i < bookCount; i++) {
            if (books[i].getTitle().toLowerCase().contains(query)) {
                matchCount++;
            }
        }

        // Pass 2: Populate the result array
        Book[] matches = new Book[matchCount];
        int destIndex = 0;
        for (int i = 0; i < bookCount; i++) {
            if (books[i].getTitle().toLowerCase().contains(query)) {
                matches[destIndex] = books[i];
                destIndex++;
            }
        }

        return matches;
    }

    /**
     * Deletes a book by its unique ID.
     * Checks both copy availability and active issue records before allowing deletion.
     * Shifts remaining elements left to maintain a contiguous array without gaps.
     *
     * @param id The book ID to delete.
     * @throws IllegalArgumentException if the book is not found.
     * @throws IllegalStateException    if copies are currently borrowed or active issue records exist.
     */
    public synchronized void deleteBook(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Book ID must be provided for deletion.");
        }

        String searchId = id.trim();
        int targetIndex = -1;

        // 1. Locate the book
        for (int i = 0; i < bookCount; i++) {
            if (books[i].getId().equalsIgnoreCase(searchId)) {
                targetIndex = i;
                break;
            }
        }

        if (targetIndex == -1) {
            throw new IllegalArgumentException("Book with ID '" + searchId + "' not found.");
        }

        Book targetBook = books[targetIndex];

        // 2. Business rule: Do not allow deletion if copies are currently borrowed or active issues exist
        if (targetBook.getAvailableQuantity() < targetBook.getTotalQuantity() || hasActiveIssuesForBook(searchId)) {
            int borrowedCopies = targetBook.getTotalQuantity() - targetBook.getAvailableQuantity();
            throw new IllegalStateException("Cannot delete book '" + targetBook.getTitle()
                    + "': " + (borrowedCopies > 0 ? borrowedCopies : "1") + " copy/copies are currently borrowed with active issue records.");
        }

        // 3. Shift remaining elements to the left to close the gap
        for (int j = targetIndex; j < bookCount - 1; j++) {
            books[j] = books[j + 1];
        }

        // 4. Clear the last reference to allow garbage collection and decrement bookCount
        books[bookCount - 1] = null;
        bookCount--;
    }

    // =========================================================================
    // Student Management Operations
    // =========================================================================

    public synchronized int getStudentCount() {
        return studentCount;
    }

    /**
     * Searches for a student by their unique ID.
     *
     * @param studentId Unique student ID.
     * @return Matching Student or null if not found.
     */
    public synchronized Student findStudentById(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            return null;
        }
        String searchId = studentId.trim();
        for (int i = 0; i < studentCount; i++) {
            if (students[i].getId().equalsIgnoreCase(searchId)) {
                return students[i];
            }
        }
        return null;
    }

    /**
     * Gets an existing student or creates a new one.
     * Reuses the existing student record when the same student ID is supplied.
     * Rejects request if the student ID exists but with a different name.
     *
     * @param studentId   Student ID.
     * @param studentName Student Name.
     * @return Matching or newly created Student.
     * @throws IllegalArgumentException if name mismatch occurs or validation fails.
     * @throws IllegalStateException    if student capacity is reached.
     */
    public synchronized Student getOrCreateStudent(String studentId, String studentName) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty.");
        }
        String cleanId = studentId.trim();

        // 1. Check if student already exists
        Student existing = findStudentById(cleanId);
        if (existing != null) {
            if (studentName != null && !studentName.trim().isEmpty()) {
                String cleanName = studentName.trim();
                if (!existing.getName().equalsIgnoreCase(cleanName)) {
                    throw new IllegalArgumentException("Student ID '" + cleanId
                            + "' is already registered to '" + existing.getName()
                            + "'. Provided name '" + cleanName + "' does not match.");
                }
            }
            return existing;
        }

        // 2. If student does not exist, studentName is required to register
        if (studentName == null || studentName.trim().isEmpty()) {
            throw new IllegalArgumentException("Student Name is required to register a new student with ID '" + cleanId + "'.");
        }

        // 3. Check array capacity
        if (studentCount >= studentCapacity) {
            throw new IllegalStateException("Student storage is full! Maximum capacity of " + studentCapacity + " students reached.");
        }

        // 4. Create and store new student
        Student newStudent = new Student(cleanId, studentName.trim());
        students[studentCount] = newStudent;
        studentCount++;
        return newStudent;
    }

    /**
     * Retrieves all registered students.
     * Returns an encapsulated copy array.
     */
    public synchronized Student[] getAllStudents() {
        Student[] result = new Student[studentCount];
        for (int i = 0; i < studentCount; i++) {
            result[i] = students[i];
        }
        return result;
    }

    /**
     * Searches students by ID or name substring.
     */
    public synchronized Student[] searchStudents(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllStudents();
        }
        String q = query.trim().toLowerCase();

        int matchCount = 0;
        for (int i = 0; i < studentCount; i++) {
            if (students[i].getId().toLowerCase().contains(q) || students[i].getName().toLowerCase().contains(q)) {
                matchCount++;
            }
        }

        Student[] matches = new Student[matchCount];
        int idx = 0;
        for (int i = 0; i < studentCount; i++) {
            if (students[i].getId().toLowerCase().contains(q) || students[i].getName().toLowerCase().contains(q)) {
                matches[idx++] = students[i];
            }
        }
        return matches;
    }

    /**
     * Calculates the number of currently active (unreturned) issues for a student.
     *
     * @param studentId Student ID.
     * @return Count of active book issues.
     */
    public synchronized int getActiveIssueCountForStudent(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            return 0;
        }
        String cleanId = studentId.trim();
        int activeCount = 0;
        for (int i = 0; i < issueCount; i++) {
            IssueRecord issue = issues[i];
            if (!issue.isReturned() && issue.getStudent().getId().equalsIgnoreCase(cleanId)) {
                activeCount++;
            }
        }
        return activeCount;
    }

    // =========================================================================
    // Issue and Return Operations
    // =========================================================================

    public synchronized int getIssueCount() {
        return issueCount;
    }

    /**
     * Issues a book to a student with comprehensive business rule validation.
     *
     * @param studentId          Student ID.
     * @param studentName        Student Name (registers new student or validates existing).
     * @param bookId             Book ID to issue.
     * @param issueDate          Date of issue (YYYY-MM-DD).
     * @param expectedReturnDate Expected due date (YYYY-MM-DD).
     * @return Created IssueRecord.
     */
    public synchronized IssueRecord issueBook(String studentId, String studentName, String bookId,
                                              String issueDate, String expectedReturnDate) {
        // 1. Check issue array capacity
        if (issueCount >= issueCapacity) {
            throw new IllegalStateException("Issue storage is full! Maximum capacity of " + issueCapacity + " issues reached.");
        }

        // 2. Validate Book exists
        if (bookId == null || bookId.trim().isEmpty()) {
            throw new IllegalArgumentException("Book ID is required.");
        }
        Book book = findById(bookId.trim());
        if (book == null) {
            throw new IllegalArgumentException("Book with ID '" + bookId.trim() + "' does not exist.");
        }

        // 3. Check if at least one copy is available
        if (!book.isAvailable()) {
            throw new IllegalStateException("Book '" + book.getTitle() + "' (ID: " + book.getId() + ") is currently Out of Stock.");
        }

        // 4. Validate or register Student
        Student student = getOrCreateStudent(studentId, studentName);

        // 5. Business rule: Do not allow the same student to issue the same book more than once simultaneously
        for (int i = 0; i < issueCount; i++) {
            IssueRecord rec = issues[i];
            if (!rec.isReturned()
                    && rec.getStudent().getId().equalsIgnoreCase(student.getId())
                    && rec.getBook().getId().equalsIgnoreCase(book.getId())) {
                throw new IllegalArgumentException("Student '" + student.getName() + "' (ID: " + student.getId()
                        + ") already has an active issue for book '" + book.getTitle()
                        + "'. The same book cannot be issued twice simultaneously to the same student.");
            }
        }

        // 6. Validate Dates
        if (issueDate == null || issueDate.trim().isEmpty()) {
            throw new IllegalArgumentException("Issue date is required.");
        }
        if (expectedReturnDate == null || expectedReturnDate.trim().isEmpty()) {
            throw new IllegalArgumentException("Expected return date is required.");
        }

        try {
            LocalDate parsedIssue = LocalDate.parse(issueDate.trim());
            LocalDate parsedExpected = LocalDate.parse(expectedReturnDate.trim());
            if (parsedExpected.isBefore(parsedIssue)) {
                throw new IllegalArgumentException("Expected return date (" + expectedReturnDate.trim()
                        + ") cannot be earlier than the issue date (" + issueDate.trim() + ").");
            }
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format. Please use YYYY-MM-DD.");
        }

        // 7. Decrease available quantity on the Book object (Abstraction via Borrowable contract)
        boolean borrowed = book.borrowItem();
        if (!borrowed) {
            throw new IllegalStateException("Unable to borrow copy. No copies available.");
        }

        // 8. Generate unique Issue ID and create IssueRecord
        String issueId = "ISS-" + (1001 + issueCount);
        IssueRecord record = new IssueRecord(issueId, student, book, issueDate.trim(), expectedReturnDate.trim());
        issues[issueCount] = record;
        issueCount++;

        return record;
    }

    /**
     * Returns a book using studentId and bookId.
     * Finds the active matching issue record, marks it returned, and increments available copies.
     *
     * @param studentId  Student ID.
     * @param bookId     Book ID.
     * @param returnDate Actual return date (defaults to today if null).
     * @return Updated IssueRecord.
     */
    public synchronized IssueRecord returnBook(String studentId, String bookId, String returnDate) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID is required for book return.");
        }
        if (bookId == null || bookId.trim().isEmpty()) {
            throw new IllegalArgumentException("Book ID is required for book return.");
        }

        String cleanStudentId = studentId.trim();
        String cleanBookId = bookId.trim();

        // 1. Locate the active matching issue record
        IssueRecord targetIssue = null;
        for (int i = 0; i < issueCount; i++) {
            IssueRecord rec = issues[i];
            if (!rec.isReturned()
                    && rec.getStudent().getId().equalsIgnoreCase(cleanStudentId)
                    && rec.getBook().getId().equalsIgnoreCase(cleanBookId)) {
                targetIssue = rec;
                break;
            }
        }

        if (targetIssue == null) {
            throw new IllegalArgumentException("No active issue found for Student ID '" + cleanStudentId
                    + "' and Book ID '" + cleanBookId + "'. Verify the IDs and check that the book was not already returned.");
        }

        // 2. Mark the issue record as returned
        String actualDate = (returnDate == null || returnDate.trim().isEmpty())
                ? LocalDate.now().toString()
                : returnDate.trim();
        targetIssue.markReturned(actualDate);

        // 3. Restore available quantity on the Book object
        targetIssue.getBook().returnItem();

        return targetIssue;
    }

    /**
     * Returns a book directly by Issue ID (used by the Issued Books table action).
     *
     * @param issueId    Unique issue record ID.
     * @param returnDate Actual return date.
     * @return Updated IssueRecord.
     */
    public synchronized IssueRecord returnBookByIssueId(String issueId, String returnDate) {
        if (issueId == null || issueId.trim().isEmpty()) {
            throw new IllegalArgumentException("Issue ID is required.");
        }
        String cleanIssueId = issueId.trim();

        IssueRecord targetIssue = null;
        for (int i = 0; i < issueCount; i++) {
            if (issues[i].getIssueId().equalsIgnoreCase(cleanIssueId)) {
                targetIssue = issues[i];
                break;
            }
        }

        if (targetIssue == null) {
            throw new IllegalArgumentException("Issue record with ID '" + cleanIssueId + "' not found.");
        }

        if (targetIssue.isReturned()) {
            throw new IllegalStateException("Issue record '" + cleanIssueId + "' has already been returned.");
        }

        String actualDate = (returnDate == null || returnDate.trim().isEmpty())
                ? LocalDate.now().toString()
                : returnDate.trim();
        targetIssue.markReturned(actualDate);
        targetIssue.getBook().returnItem();

        return targetIssue;
    }

    /**
     * Retrieves all active (unreturned) issue records.
     *
     * @return Array of active IssueRecords.
     */
    public synchronized IssueRecord[] getActiveIssues() {
        int activeCount = 0;
        for (int i = 0; i < issueCount; i++) {
            if (!issues[i].isReturned()) {
                activeCount++;
            }
        }

        IssueRecord[] activeList = new IssueRecord[activeCount];
        int destIndex = 0;
        for (int i = 0; i < issueCount; i++) {
            if (!issues[i].isReturned()) {
                activeList[destIndex++] = issues[i];
            }
        }
        return activeList;
    }

    /**
     * Retrieves all issue records (both active and returned).
     */
    public synchronized IssueRecord[] getAllIssues() {
        IssueRecord[] all = new IssueRecord[issueCount];
        for (int i = 0; i < issueCount; i++) {
            all[i] = issues[i];
        }
        return all;
    }

    /**
     * Checks if a book has any active, unreturned issues.
     */
    public synchronized boolean hasActiveIssuesForBook(String bookId) {
        if (bookId == null || bookId.trim().isEmpty()) {
            return false;
        }
        String cleanId = bookId.trim();
        for (int i = 0; i < issueCount; i++) {
            if (!issues[i].isReturned() && issues[i].getBook().getId().equalsIgnoreCase(cleanId)) {
                return true;
            }
        }
        return false;
    }

    // =========================================================================
    // Dashboard Summary Metrics
    // =========================================================================

    public synchronized int getTotalBookTitles() {
        return bookCount;
    }

    public synchronized int getTotalCopies() {
        int sum = 0;
        for (int i = 0; i < bookCount; i++) {
            sum += books[i].getTotalQuantity();
        }
        return sum;
    }

    public synchronized int getAvailableCopies() {
        int sum = 0;
        for (int i = 0; i < bookCount; i++) {
            sum += books[i].getAvailableQuantity();
        }
        return sum;
    }

    public synchronized int getIssuedCopies() {
        int activeIssues = 0;
        for (int i = 0; i < issueCount; i++) {
            if (!issues[i].isReturned()) {
                activeIssues++;
            }
        }
        return activeIssues;
    }

    // =========================================================================
    // Late Fee Management Operations
    // =========================================================================

    public synchronized int getLateFeePerDay() {
        return lateFeePerDay;
    }

    public synchronized void setLateFeePerDay(int rate) {
        if (rate < 0) {
            throw new IllegalArgumentException("Late fee rate cannot be negative.");
        }
        this.lateFeePerDay = rate;
    }

    /**
     * Finds an issue record by unique Issue ID.
     *
     * @param issueId Unique issue identifier (e.g. "ISS-1001").
     * @return Matching IssueRecord or null.
     */
    public synchronized IssueRecord findIssueById(String issueId) {
        if (issueId == null || issueId.trim().isEmpty()) {
            return null;
        }
        String cleanId = issueId.trim();
        for (int i = 0; i < issueCount; i++) {
            if (issues[i].getIssueId().equalsIgnoreCase(cleanId)) {
                return issues[i];
            }
        }
        return null;
    }

    /**
     * Retrieves all applicable late fee records (books that are currently overdue
     * or have an outstanding/paid late fee).
     *
     * @return Array of matching IssueRecords.
     */
    public synchronized IssueRecord[] getLateFeeRecords() {
        return getLateFeeRecords(null, null);
    }

    /**
     * Retrieves filtered and searched late fee records.
     * ZERO collections: 2-pass array allocation.
     *
     * @param searchQuery  Optional search text matching student ID, student name, book ID, or title.
     * @param statusFilter Optional filter: "all", "pending", or "paid".
     * @return Array of matching IssueRecords.
     */
    public synchronized IssueRecord[] getLateFeeRecords(String searchQuery, String statusFilter) {
        String q = (searchQuery == null) ? "" : searchQuery.trim().toLowerCase();
        String filter = (statusFilter == null) ? "all" : statusFilter.trim().toLowerCase();

        // Pass 1: Count matching records
        int matchCount = 0;
        for (int i = 0; i < issueCount; i++) {
            IssueRecord rec = issues[i];
            if (isLateFeeApplicable(rec) && matchesLateFeeFilter(rec, filter) && matchesLateFeeSearch(rec, q)) {
                matchCount++;
            }
        }

        // Pass 2: Populate result array
        IssueRecord[] result = new IssueRecord[matchCount];
        int destIndex = 0;
        for (int i = 0; i < issueCount; i++) {
            IssueRecord rec = issues[i];
            if (isLateFeeApplicable(rec) && matchesLateFeeFilter(rec, filter) && matchesLateFeeSearch(rec, q)) {
                result[destIndex++] = rec;
            }
        }
        return result;
    }

    /**
     * Checks if an issue record is applicable for late fee tracking:
     * Overdue days > 0 OR late fee has been paid/collected.
     */
    public boolean isLateFeeApplicable(IssueRecord rec) {
        if (rec == null) return false;
        return rec.calculateOverdueDays() > 0 || rec.isLateFeePaid() || rec.getLateFeePaidAmount() > 0;
    }

    private boolean matchesLateFeeFilter(IssueRecord rec, String filter) {
        if (filter == null || filter.isEmpty() || "all".equals(filter)) {
            return true;
        }
        if ("pending".equals(filter)) {
            return !rec.isLateFeePaid() && rec.calculateOverdueDays() > 0;
        }
        if ("paid".equals(filter)) {
            return rec.isLateFeePaid();
        }
        return true;
    }

    private boolean matchesLateFeeSearch(IssueRecord rec, String query) {
        if (query == null || query.isEmpty()) {
            return true;
        }
        return rec.getStudent().getId().toLowerCase().contains(query)
                || rec.getStudent().getName().toLowerCase().contains(query)
                || rec.getBook().getId().toLowerCase().contains(query)
                || rec.getBook().getTitle().toLowerCase().contains(query)
                || rec.getIssueId().toLowerCase().contains(query);
    }

    /**
     * Marks the late fee for an issue record as paid.
     * Prevents duplicate payments and validates that fee is outstanding.
     * Does not alter the book's issue or return status.
     *
     * @param issueId Unique issue ID.
     * @return Updated IssueRecord.
     */
    public synchronized IssueRecord payLateFee(String issueId) {
        if (issueId == null || issueId.trim().isEmpty()) {
            throw new IllegalArgumentException("Issue ID is required to mark late fee as paid.");
        }
        IssueRecord target = findIssueById(issueId.trim());
        if (target == null) {
            throw new IllegalArgumentException("Issue record with ID '" + issueId.trim() + "' not found.");
        }

        if (target.isLateFeePaid()) {
            throw new IllegalStateException("Late fee for Issue ID '" + issueId.trim() + "' has already been marked as paid.");
        }

        int overdueDays = target.calculateOverdueDays();
        if (overdueDays <= 0) {
            throw new IllegalStateException("Book for Issue ID '" + issueId.trim() + "' is not overdue and has no outstanding late fee.");
        }

        int feeToPay = target.calculateLateFee(lateFeePerDay);
        target.markLateFeePaid(feeToPay, LocalDate.now().toString());
        return target;
    }

    // =========================================================================
    // Late Fee Summary Metrics
    // =========================================================================

    /**
     * Total books currently overdue (active unreturned issues past due date).
     */
    public synchronized int getTotalOverdueBooks() {
        int count = 0;
        for (int i = 0; i < issueCount; i++) {
            if (!issues[i].isReturned() && issues[i].calculateOverdueDays() > 0) {
                count++;
            }
        }
        return count;
    }

    /**
     * Total unique students with pending late fees (handles multiple books per student).
     */
    public synchronized int getTotalStudentsWithPendingFines() {
        String[] uniqueIds = new String[issueCount];
        int uniqueCount = 0;
        for (int i = 0; i < issueCount; i++) {
            IssueRecord rec = issues[i];
            if (!rec.isLateFeePaid() && rec.calculateOverdueDays() > 0) {
                String sid = rec.getStudent().getId();
                boolean exists = false;
                for (int j = 0; j < uniqueCount; j++) {
                    if (uniqueIds[j].equalsIgnoreCase(sid)) {
                        exists = true;
                        break;
                    }
                }
                if (!exists) {
                    uniqueIds[uniqueCount++] = sid;
                }
            }
        }
        return uniqueCount;
    }

    /**
     * Total outstanding late fees in rupees across all pending overdue records.
     */
    public synchronized int getTotalOutstandingLateFees() {
        int sum = 0;
        for (int i = 0; i < issueCount; i++) {
            IssueRecord rec = issues[i];
            if (!rec.isLateFeePaid() && rec.calculateOverdueDays() > 0) {
                sum += rec.calculateLateFee(lateFeePerDay);
            }
        }
        return sum;
    }

    /**
     * Total collected late fees in rupees across all settled/paid records.
     */
    public synchronized int getTotalCollectedLateFees() {
        int sum = 0;
        for (int i = 0; i < issueCount; i++) {
            IssueRecord rec = issues[i];
            if (rec.isLateFeePaid()) {
                sum += rec.getLateFeePaidAmount();
            }
        }
        return sum;
    }
}
