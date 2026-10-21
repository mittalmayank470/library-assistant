# Object-Oriented Programming (OOP) in the Library Management System

This document provides a thorough, code-grounded explanation of how Object-Oriented Programming (OOP) concepts are implemented throughout the Library Management System. It is structured to help you confidently explain each concept during your project presentation and viva voce.

---

## 1. What is Object-Oriented Programming (OOP)?

**Object-Oriented Programming (OOP)** is a programming paradigm that organizes software design around **data (attributes)** and **behaviors (methods)** encapsulated within **objects**, rather than loose procedural functions.

The four pillars of OOP are:
1. **Encapsulation**
2. **Inheritance**
3. **Polymorphism**
4. **Abstraction**

Each pillar is implemented using real domain entities in this project without artificial or unnecessary code.

---

## 2. The Four Pillars of OOP in This Codebase

### A. Encapsulation (Data Hiding and Boundary Validation)

#### Definition
**Encapsulation** is the bundling of data and the methods that operate on that data into a single class, while restricting direct external access to prevent unintended corruption.

#### Implementation in the Project:
1. **Private Access Modifiers:**
   In [Book.java](file:///backend/src/Book.java), [Student.java](file:///backend/src/Student.java), and [IssueRecord.java](file:///backend/src/IssueRecord.java), all fields are declared `private`:
   ```java
   public class Book implements Borrowable {
       private String id;
       private String title;
       private String author;
       private int totalQuantity;
       private int availableQuantity;
       ...
   }
   ```
   No external class can directly assign `book.availableQuantity = -5;` or corrupt internal state.

2. **Guarded Constructors:**
   Constructor validation ensures that an object is never initialized in an invalid state:
   ```java
   public Book(String id, String title, String author, int totalQuantity) {
       validateId(id);
       validateStringField(title, "Book title");
       validateStringField(author, "Author name");
       validateTotalQuantity(totalQuantity);

       this.id = id.trim();
       this.title = title.trim();
       this.author = author.trim();
       this.totalQuantity = totalQuantity;
       this.availableQuantity = totalQuantity;
   }
   ```

3. **Controlled Mutators:**
   State modifications are controlled through validated methods such as `borrowItem()` and `returnItem()`, ensuring available quantities never drop below 0 or exceed the total quantity.

4. **Array Encapsulation in [Library.java](file:///backend/src/Library.java):**
   The internal storage arrays `Book[] books`, `Student[] students`, and `IssueRecord[] issues` are `private`. When `getAllBooks()` or `getActiveIssues()` is called, a newly allocated copy of active elements is returned, preventing external code from mutating the internal array or bypassing counters.

---

### B. Inheritance (Code Reuse and IS-A Relationship)

#### Definition
**Inheritance** allows a child class (subclass) to inherit attributes and methods from an existing parent class (superclass) using the `extends` keyword.

#### Implementation in the Project:
- **Superclass:** [Person.java](file:///backend/src/Person.java) defines shared attributes (`id`, `name`) and getters common to any human participant.
- **Subclass:** [Student.java](file:///backend/src/Student.java) extends `Person`:
  ```java
  public class Student extends Person {
      private String department;

      public Student(String id, String name, String department) {
          super(id, name); // Calls superclass constructor - Inheritance
          this.department = department.trim();
      }
      ...
  }
  ```
- **The Role of `super(id, name)`:**
  The `super` call delegates the initialization of `id` and `name` to `Person`'s constructor, ensuring base validation runs before the subclass initializes its own `department` field.

---

### C. Polymorphism (Runtime Dynamic Method Dispatch)

#### Definition
**Polymorphism** ("many forms") allows objects of different subclasses to be treated through a common superclass reference, while executing subclass-specific behavior at runtime.

#### Implementation in the Project:
1. In `Person.java`, an abstract method is declared:
   ```java
   public abstract String getRoleDescription();
   ```
2. In `Student.java`, this method is overridden with `@Override`:
   ```java
   @Override
   public String getRoleDescription() {
       return "Student Member [ID: " + getId() + ", Name: " + getName()
               + ", Department: " + department + "] - Eligible to borrow library books.";
   }
   ```
3. In [Main.java](file:///backend/src/Main.java), runtime polymorphism is demonstrated:
   ```java
   // Superclass reference holding a subclass instance
   Person personRef = new Student("S-2024", "Priya Sharma", "Computer Science");

   // Dynamic method dispatch executes Student's overridden method at runtime
   System.out.println(personRef.getRoleDescription());
   ```
   Even though `personRef` is of compile-time type `Person`, the Java Virtual Machine dynamically invokes `Student`'s implementation based on the actual object on the heap.

---

### D. Abstraction (Hiding Implementation Details)

#### Definition
**Abstraction** focuses on exposing the essential interface of an entity while hiding the underlying implementation complexities from the caller.

#### Implementation in the Project:
1. **Interface Contract ([Borrowable.java](file:///backend/src/Borrowable.java)):**
   Declares the checkout contract:
   ```java
   public interface Borrowable {
       boolean isAvailable();
       boolean borrowItem();
       boolean returnItem();
   }
   ```
   `Book.java` implements `Borrowable`. Callers can interact with a borrowable item through the `Borrowable` interface without needing to know internal field names or how copies are counted.
2. **Abstract Class ([Person.java](file:///backend/src/Person.java)):**
   Declared `public abstract class Person`. It cannot be instantiated directly with `new Person(...)` because a generic person cannot exist in the library without a specific role (like `Student`). It defines a template and enforces subclass implementation.

---

## 3. Object References (Association vs Flat Duplication)

In [IssueRecord.java](file:///backend/src/IssueRecord.java), rather than duplicating student names, student IDs, book titles, and authors as flat strings, the class holds **direct object references**:
```java
public class IssueRecord {
    private final String issueId;
    private final Student student; // Direct reference to existing Student object
    private final Book book;       // Direct reference to existing Book object
    private final String issueDate;
    private final String expectedReturnDate;
    private String actualReturnDate;
    private boolean returned;
    ...
}
```

### Why Object References are Better:
1. **Single Source of Truth:** If student information or book information needs updating, the issue record automatically reflects it because it points to the same object in heap memory.
2. **Direct Method Invocation:** When returning a book, `activeIssue.getBook().returnItem()` directly calls the book's method to increase its available copies.
3. **Memory Efficiency:** Avoids duplicating strings in heap memory.

---

## 4. Arrays of Objects vs Java Collections

To strictly comply with project requirements and demonstrate data structure mastery:
- **Zero Collection Classes:** `ArrayList`, `HashMap`, and `LinkedList` are NOT used.
- **Fixed-Size Arrays:**
  - `Book[] books = new Book[bookCapacity];`
  - `Student[] students = new Student[studentCapacity];`
  - `IssueRecord[] issues = new IssueRecord[issueCapacity];`
- **Capacity Management:**
  Before inserting any record, the code verifies capacity:
  ```java
  if (count >= capacity) {
      throw new IllegalStateException("Storage capacity reached.");
  }
  ```
- **Linear Searching:**
  Searching loops through `0` to `count - 1`:
  ```java
  for (int i = 0; i < count; i++) {
      if (books[i].getId().equalsIgnoreCase(searchId)) {
          return books[i];
      }
  }
  ```
- **Contiguous Array Shifting on Deletion:**
  When deleting an element at `targetIndex`, remaining elements are shifted left to prevent gaps:
  ```java
  for (int j = targetIndex; j < bookCount - 1; j++) {
      books[j] = books[j + 1];
  }
  books[bookCount - 1] = null; // Clear reference for garbage collection
  bookCount--;
  ```

---

## 5. Separation of Concerns (Architecture)

The project strictly separates responsibilities across classes:

| Class | Single Responsibility |
| :--- | :--- |
| **`Book.java`** | Holds book attributes, validates data, implements `Borrowable`. |
| **`Person.java`** | Abstract base class defining common person properties and contracts. |
| **`Student.java`** | Models student members; overrides `getRoleDescription()`. |
| **`IssueRecord.java`** | Represents an issue transaction referencing `Student` and `Book`. |
| **`Library.java`** | Contains core business logic, validation rules, and array storage. |
| **`LibraryApi.java`** | Handles HTTP routing, JSON serialization/parsing, and static file delivery. |
| **`Main.java`** | Entry point, runs the OOP demonstration, seeds data, and starts the server. |
| **`Borrowable.java`** | Interface defining the borrowing contract. |

This separation ensures that business rules live entirely in Java domain models rather than in HTTP handlers or JavaScript files.
