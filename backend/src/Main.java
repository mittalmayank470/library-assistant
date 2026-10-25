import com.sun.net.httpserver.HttpServer;
import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.time.LocalDate;

/**
 * Main application entry point for the Library Management System.
 *
 * Responsibilities:
 * 1. Runs the live Object-Oriented Programming (OOP) demonstration at startup.
 * 2. Initializes the array-based Library with fixed capacities.
 * 3. Pre-populates realistic sample data for instant testing in the Web UI.
 * 4. Starts the lightweight built-in HTTP server to serve both the Web UI and REST API.
 */
public class Main {

    public static final int SERVER_PORT = 8080;
    public static final int BOOK_CAPACITY = 50;
    public static final int STUDENT_CAPACITY = 50;
    public static final int ISSUE_CAPACITY = 100;

    public static void main(String[] args) {
        System.out.println("===============================================================");
        System.out.println("       LIBRARY MANAGEMENT SYSTEM - CORE JAVA & OOP            ");
        System.out.println("===============================================================");

        // Step 1: Run the Core OOP Principles Demonstration
        runOopDemonstration();

        // Step 2: Initialize Core Business Logic (Library with fixed-size arrays)
        Library library = new Library(BOOK_CAPACITY, STUDENT_CAPACITY, ISSUE_CAPACITY);
        System.out.println("[Backend] Initialized Library with fixed array capacities:");
        System.out.println("          - Books: " + BOOK_CAPACITY);
        System.out.println("          - Students: " + STUDENT_CAPACITY);
        System.out.println("          - Issue Records: " + ISSUE_CAPACITY);

        // Pre-populate with a few sample records for immediate demonstration in the Web UI
        populateSampleData(library);

        // Step 3: Locate Frontend Static Assets Directory
        File frontendDir = findFrontendDirectory();
        System.out.println("[Backend] Serving frontend static assets from: " + frontendDir.getAbsolutePath());

        // Step 4: Start Built-in HTTP Server
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(SERVER_PORT), 0);
            LibraryApi apiHandler = new LibraryApi(library, frontendDir);

            // Map all routes to LibraryApi
            server.createContext("/", apiHandler);
            server.setExecutor(null); // Default executor
            server.start();

            System.out.println("---------------------------------------------------------------");
            System.out.println(" [SUCCESS] Server is running at: http://localhost:" + SERVER_PORT);
            System.out.println(" Open this URL in your web browser to use the modern Web UI!");
            System.out.println(" Press Ctrl+C in this terminal to stop the server.");
            System.out.println("---------------------------------------------------------------");

        } catch (IOException e) {
            System.err.println("[Error] Failed to start HTTP server on port " + SERVER_PORT + ": " + e.getMessage());
        }
    }

    /**
     * Demonstrates all four fundamental pillars of Object-Oriented Programming
     * using the actual domain classes of this project.
     */
    private static void runOopDemonstration() {
        System.out.println("\n>>> [OOP DEMONSTRATION] Verifying Four Pillars of OOP in Code <<<");

        // 1. Encapsulation:
        // Direct field access (e.g. book.title) is forbidden because fields are private.
        // Data is validated upon creation and accessed only via getters.
        Book demoBook = new Book("B-100", "Object-Oriented Software Construction", "Bertrand Meyer", 4);
        System.out.println("1. Encapsulation Demonstrated:");
        System.out.println("   - Private fields protect internal state.");
        System.out.println("   - Validated Book created: " + demoBook.toString());
        System.out.println("   - Read via getter: Title = \"" + demoBook.getTitle() + "\", Available = " + demoBook.getAvailableQuantity());

        // 2. Inheritance:
        // Student extends Person, calling super(id, name) to reuse superclass attributes.
        Student student = new Student("S-2024", "Priya Sharma", "Computer Science");
        System.out.println("\n2. Inheritance Demonstrated:");
        System.out.println("   - Student extends Person and reuses base id/name via super().");
        System.out.println("   - Student Object: " + student.toString());

        // 3. Polymorphism (Runtime / Dynamic Method Dispatch):
        // A Person superclass reference points to a Student subclass instance.
        // Calling getRoleDescription() dynamically invokes Student's overridden method.
        Person personRef = student;
        System.out.println("\n3. Polymorphism Demonstrated:");
        System.out.println("   - Person reference holding a Student object: (Person personRef = student)");
        System.out.println("   - Dynamic dispatch: personRef.getRoleDescription() ->");
        System.out.println("     \"" + personRef.getRoleDescription() + "\"");

        // 4. Abstraction:
        // Borrowable interface defines the contract without exposing array or book details.
        // Person abstract class defines abstract method getRoleDescription().
        Borrowable borrowableItem = demoBook;
        System.out.println("\n4. Abstraction Demonstrated:");
        System.out.println("   - Borrowable interface hides internal book management.");
        System.out.println("   - borrowableItem.isAvailable() -> " + borrowableItem.isAvailable());
        borrowableItem.borrowItem();
        System.out.println("   - After borrowItem(): availableQuantity is now " + demoBook.getAvailableQuantity());
        borrowableItem.returnItem();
        System.out.println("   - After returnItem(): availableQuantity restored to " + demoBook.getAvailableQuantity());

        // 5. Object References (Composition/Association):
        // IssueRecord holds references to Student and Book objects.
        IssueRecord demoIssue = new IssueRecord("ISS-001", student, demoBook, "2026-10-15", "2026-10-25");
        System.out.println("\n5. Object References & Domain Modeling Demonstrated:");
        System.out.println("   - IssueRecord maintains references to Student (" + demoIssue.getStudent().getName()
                + ") and Book (" + demoIssue.getBook().getTitle() + ").");
        System.out.println("   - Status: " + demoIssue.getStatus());
        System.out.println(">>> [OOP DEMONSTRATION COMPLETE] <<<\n");
    }

    /**
     * Seeds initial books, students, and sample issue for convenient live demonstration.
     */
    private static void populateSampleData(Library library) {
        try {
            // Seed sample books
            library.addBook(new Book("101", "Core Java: Fundamentals", "Cay S. Horstmann", 5));
            library.addBook(new Book("102", "Effective Java", "Joshua Bloch", 3));
            library.addBook(new Book("103", "Design Patterns: Elements of Reusable Object-Oriented Software", "Erich Gamma et al.", 4));
            library.addBook(new Book("104", "Clean Code: A Handbook of Agile Software Craftsmanship", "Robert C. Martin", 2));

            // Seed sample students
            library.getOrCreateStudent("S-201", "Priya Sharma");
            library.getOrCreateStudent("S-202", "Rahul Verma");
            library.getOrCreateStudent("S-203", "Ananya Iyer");

            // Seed active on-time issue (S-201, Book 101 - Due in 7 days, No fine)
            LocalDate today = LocalDate.now();
            String issueDate = today.minusDays(3).toString();
            String expectedReturnDate = today.plusDays(7).toString();
            library.issueBook("S-201", "Priya Sharma", "101", issueDate, expectedReturnDate);

            // Seed active overdue issue (S-202, Book 102 - 5 days overdue, ₹25 pending fine)
            String overdueIssueDate = today.minusDays(15).toString();
            String overdueExpectedDate = today.minusDays(5).toString();
            library.issueBook("S-202", "Rahul Verma", "102", overdueIssueDate, overdueExpectedDate);

            // Seed returned-late issue with settled payment (S-203, Book 103 - 6 days overdue, ₹30 paid fine)
            String returnedIssueDate = today.minusDays(20).toString();
            String returnedExpectedDate = today.minusDays(10).toString();
            String actualReturnDate = today.minusDays(4).toString();
            IssueRecord settledRecord = library.issueBook("S-203", "Ananya Iyer", "103", returnedIssueDate, returnedExpectedDate);
            library.returnBookByIssueId(settledRecord.getIssueId(), actualReturnDate);
            settledRecord.markLateFeePaid(30, actualReturnDate);

            System.out.println("[Backend] Pre-loaded " + library.getCount() + " books, "
                    + library.getStudentCount() + " students, and "
                    + library.getIssueCount() + " issues (including active overdue & settled late fees) into in-memory storage.");
        } catch (Exception e) {
            System.err.println("[Backend] Warning during sample data population: " + e.getMessage());
        }
    }

    /**
     * Resolves the frontend directory relative to current working directory or known project locations.
     */
    private static File findFrontendDirectory() {
        File[] candidatePaths = new File[] {
            new File("frontend"),
            new File("../frontend"),
            new File("LibraryManagementSystem/frontend"),
            new File("../../frontend")
        };

        for (File dir : candidatePaths) {
            if (dir.exists() && dir.isDirectory() && new File(dir, "index.html").exists()) {
                return dir;
            }
        }

        // Default to "frontend" in current folder
        return new File("frontend");
    }
}
