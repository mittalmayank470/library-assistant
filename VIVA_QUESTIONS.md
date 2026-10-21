# Library Management System — Viva Voce Questions & Answers

This guide contains **15 essential questions and clear, comprehensive answers** designed specifically for your college project demonstration and viva examination. Every answer is directly tied to the actual code implemented in this project.

---

### Q1. What is the main objective of this project, and what are its key features?
**Answer:**
The objective of this project is to build a functional, reliable Library Management System that demonstrates a solid understanding of **Core Java**, **Object-Oriented Programming (OOP)**, and data structures (fixed-size arrays), paired with a modern web administration dashboard (HTML, CSS, Vanilla JavaScript).

The key features are:
1. **Dashboard & Live Metrics:** Displays total book titles, total copies, available copies, and currently issued copies in real time from the backend.
2. **Book Issue & Return:** Validates book availability, creates issue records, decreases/increases available quantities, and prevents duplicate active loans.
3. **All Books Catalog:** Complete library catalog with search, add book, and gap-free deletion (prevented if copies are actively borrowed).
4. **Issued Books Tracking:** Real-time table of active issues with dynamic `Issued` vs `Overdue` status badges and direct return capability.
5. **Student Information:** Automatically tracks registered students and calculates their active borrowed book counts.

---

### Q2. What is the difference between a Class and an Object? Give an example from your project.
**Answer:**
- A **Class** is a blueprint or template that defines the attributes (fields) and behaviors (methods) that its instances will have.
  - *Example in code:* `Book.java` is a class defining fields `id`, `title`, `author`, `totalQuantity`, and `availableQuantity`.
- An **Object** is an actual runtime instance created in the JVM heap memory using the `new` keyword.
  - *Example in code:* `Book book = new Book("101", "Core Java", "Cay Horstmann", 5);` creates a concrete object with its own distinct state in memory.

---

### Q3. How is Encapsulation implemented in your project, and why is it important?
**Answer:**
**Encapsulation** is the bundling of data and the methods that operate on that data into a single class, while restricting direct external access to internal fields (data hiding).

In our project:
1. All entity fields in `Book.java`, `Student.java`, and `IssueRecord.java` are declared `private`.
2. Direct unauthorized modification (e.g., `book.availableQuantity = -10;`) is blocked.
3. Constructors validate all inputs (e.g. non-empty strings, positive quantities) before setting state.
4. In `Library.java`, internal arrays (`books`, `students`, `issues`) are `private`. Query methods like `getAllBooks()` return a newly allocated copy of active elements, preventing external tampering with internal storage.

---

### Q4. How is Inheritance demonstrated in your codebase? What is the purpose of `super()`?
**Answer:**
**Inheritance** allows a child class to inherit fields and methods from a parent class using the `extends` keyword, promoting code reusability and establishing an "IS-A" relationship.

In our project:
- `Person.java` is the abstract superclass containing attributes common to any person: `id` and `name`.
- `Student.java` extends `Person`:
  ```java
  public class Student extends Person {
      private String department;

      public Student(String id, String name, String department) {
          super(id, name); // Calls superclass constructor
          this.department = department.trim();
      }
  }
  ```
- **What `super()` does:** It invokes the constructor of the `Person` parent class to initialize and validate the inherited `id` and `name` fields before the `Student` subclass initializes its own `department` field.

---

### Q5. What is Runtime Polymorphism, and how is it demonstrated in your code?
**Answer:**
**Runtime Polymorphism** (or Dynamic Method Dispatch) occurs when an overridden method call is resolved at runtime based on the actual object on the heap rather than the reference type.

In our project:
1. `Person.java` declares an abstract method:
   ```java
   public abstract String getRoleDescription();
   ```
2. `Student.java` overrides this method with student-specific behavior:
   ```java
   @Override
   public String getRoleDescription() {
       return "Student Member [ID: " + getId() + ", Name: " + getName() + "] - Eligible to borrow library books.";
   }
   ```
3. In `Main.java`, a `Person` superclass reference points to a `Student` object:
   ```java
   Person personRef = new Student("S-2024", "Priya Sharma", "Computer Science");
   System.out.println(personRef.getRoleDescription());
   ```
At runtime, the JVM dynamically dispatches the call to `Student`'s overridden method.

---

### Q6. What is Abstraction, and how does your project use both an Interface and an Abstract Class?
**Answer:**
**Abstraction** means exposing the essential contract/interface while hiding the underlying implementation details.

In our project:
1. **Interface (`Borrowable.java`):**
   Defines the contract: `isAvailable()`, `borrowItem()`, and `returnItem()`. `Book.java` implements this interface. Any caller using a `Borrowable` reference can borrow or return copies without knowing the internal variables or how the quantities are stored.
2. **Abstract Class (`Person.java`):**
   Cannot be instantiated directly with `new Person(...)` because a generic person cannot exist in a library without a specific role. It enforces that concrete subclasses (like `Student`) must implement `getRoleDescription()`.

---

### Q7. What are Object References, and how are they used in `IssueRecord.java`?
**Answer:**
Rather than storing flat, duplicated strings (like student name, book title, author) inside an issue transaction, `IssueRecord.java` holds **direct object references** to the existing `Student` and `Book` objects:
```java
public class IssueRecord {
    private final String issueId;
    private final Student student; // Reference to Student object
    private final Book book;       // Reference to Book object
    ...
}
```
**Benefits:**
- **Single Source of Truth:** Any change to book or student attributes is automatically reflected in the issue record.
- **Direct Behavior:** When returning a book, `activeIssue.getBook().returnItem()` directly calls the book's method to increment its available count.
- **Memory Efficiency:** Avoids duplicating text strings across the JVM heap.

---

### Q8. Why did you use fixed-size Java arrays instead of `ArrayList` or collections?
**Answer:**
1. **Academic Demonstration of Data Structures:** Using raw arrays (`Book[]`, `Student[]`, `IssueRecord[]`) demonstrates core algorithmic skills—manual capacity checking, boundary validation, and index shifting—rather than relying on high-level libraries.
2. **Explicit Counter Tracking:** We maintain integer variables (`bookCount`, `studentCount`, `issueCount`) to track occupied positions.
3. **No Hidden Overhead:** Arrays provide direct, deterministic memory allocation and zero framework dependencies.

---

### Q9. How does array deletion work, and how do you prevent null gaps?
**Answer:**
When a book is deleted at index `k` in `Library.java`:
1. We shift all subsequent elements to the left by one position:
   ```java
   for (int j = targetIndex; j < bookCount - 1; j++) {
       books[j] = books[j + 1];
   }
   ```
2. We explicitly clear the last slot to allow garbage collection:
   ```java
   books[bookCount - 1] = null;
   bookCount--;
   ```
3. This guarantees that elements from index `0` to `bookCount - 1` are always contiguous, preventing `NullPointerException`s during linear searches.

---

### Q10. What business rules are enforced when issuing a book?
**Answer:**
In `Library.java`:
1. **Book Existence:** Verifies that the requested `bookId` exists in the array.
2. **Stock Availability:** Verifies `book.isAvailable()` (`availableQuantity > 0`).
3. **Duplicate Borrowing Check:** Iterates through active issues to ensure the same student does not borrow the same book twice simultaneously.
4. **Student Verification:** Reuses existing student records; if the ID is already registered under a different name, the request is rejected with a clear error.
5. **Date Validation:** Verifies that Expected Return Date is not earlier than Issue Date.
6. **State Mutation:** Decreases `availableQuantity` by 1 and records the new `IssueRecord`.

---

### Q11. How does book return work, and how is status (Issued vs Overdue) determined?
**Answer:**
- **Return Logic:**
  1. Locates the active issue matching `studentId` and `bookId` (or matching `issueId`).
  2. Marks the record as returned (`issue.markReturned(returnDate)`).
  3. Restores 1 available copy on the book (`book.returnItem()`).
- **Dynamic Status Determination:**
  In `IssueRecord.java`:
  - If `returned == true` -> Status is `"Returned"`.
  - If `!returned` and `LocalDate.now().isAfter(expectedReturnDate)` -> Status is `"Overdue"`.
  - Otherwise -> Status is `"Issued"`.

---

### Q12. Why can't a book with active issues be deleted?
**Answer:**
Deleting a book that is currently checked out would break referential integrity:
1. Active `IssueRecord`s reference that `Book` object.
2. If the book was deleted, the borrower could never properly check the book back into the catalog.
3. In `Library.java`, `deleteBook()` explicitly checks `hasActiveIssuesForBook(id)` and throws an `IllegalStateException` if copies are currently borrowed.

---

### Q13. How does the Web UI communicate with the Core Java backend?
**Answer:**
- The Java backend runs the JDK's built-in `com.sun.net.httpserver.HttpServer` on port `8080`.
- `LibraryApi.java` acts as the controller:
  - Listens for incoming HTTP requests (`GET`, `POST`, `DELETE`).
  - Parses incoming JSON strings and URL query parameters.
  - Calls business methods on the `Library` instance.
  - Formats responses into JSON and sets standard HTTP status codes (`200 OK`, `201 Created`, `400 Bad Request`, `404 Not Found`, `409 Conflict`).
- In the frontend, `script.js` uses standard `fetch()` and `async/await` to send requests and update the DOM dynamically without reloading the page.

---

### Q14. Why is the frontend served from the same Java HTTP server?
**Answer:**
Serving `index.html`, `style.css`, and `script.js` directly from `LibraryApi.java` ensures the frontend UI and the REST API share the exact same **Origin** (`http://localhost:8080`):
1. **No CORS Issues:** Eliminates Cross-Origin Resource Sharing restrictions in modern browsers.
2. **Single-Command Startup:** Running `java -cp backend/src Main` or `./run.sh` launches both the backend and frontend simultaneously without requiring Node.js, Apache, or separate web servers.

---

### Q15. Why does the application lose data when restarted? How would you implement persistence in the future?
**Answer:**
- **Why data resets:** All domain objects (`Book`, `Student`, `IssueRecord`) reside in volatile RAM inside the Java Virtual Machine heap memory. When the server process terminates, the operating system reclaims the JVM memory space.
- **Future Persistence Options:**
  1. **File Storage:** Serialize records to a JSON or CSV file on disk during shutdown and reload them upon startup using Java File I/O.
  2. **Relational Database:** Connect to MySQL, PostgreSQL, or SQLite using JDBC (Java Database Connectivity) to store records in relational tables.
