# Library Management System

A polished, modern **Library Management System** built with **Core Java**, **Object-Oriented Programming (OOP)**, and a responsive **Web UI** (HTML5, CSS3, Vanilla JavaScript).

Designed specifically for an academic college presentation and viva examination, this project demonstrates deep mastery of Core Java, data structures (fixed-size arrays), and the four foundational pillars of OOP (Encapsulation, Inheritance, Polymorphism, Abstraction) without external frameworks, Spring Boot, or databases.

---

## 1. Project Overview

- **Backend:** Core Java running on the standard JDK HTTP server (`com.sun.net.httpserver.HttpServer`).
- **Frontend:** Modern admin-dashboard interface built with pure HTML5, CSS3, and Vanilla JavaScript (Fetch API).
- **Persistent Sidebar Navigation:** Seamless switching between screens (Dashboard, All Books, Issued Books, Student Information) without page reloads.
- **In-Memory Storage:** Strictly fixed-size Java arrays (`Book[]`, `Student[]`, `IssueRecord[]`) with manual capacity tracking and linear searching.
- **Strict Restrictions Respected:**
  - **Zero Java Collections:** No `ArrayList`, `LinkedList`, `HashMap`, `HashSet`, etc.
  - **No Database / JDBC:** Pure in-memory state; resets on restart.
  - **No Frameworks:** No Spring Boot, Hibernate, React, Angular, or Vue.
  - **Complete Separation:** Frontend static assets and Java backend code are in completely separate directories and files.

---

## 2. Screens & Features

### Screen 1: Dashboard / Issue & Return (Default Home Screen)
- **Summary Metrics Cards:** Real-time metrics fetched from the Java backend:
  - Total Book Titles (unique catalog entries)
  - Total Book Copies (sum of all physical copies)
  - Available Copies (ready for checkout)
  - Currently Issued Copies (active borrower issues)
- **Issue a Book (Section A):**
  - Fields: Student ID, Student Name, Book ID, Issue Date, Expected Return Date.
  - Automatically validates book availability and checks out 1 copy.
  - Reuses existing student records if the same Student ID is provided, rejecting name mismatches.
  - Enforces rule: The same student cannot borrow the same book twice simultaneously.
  - Validates that Expected Return Date is not earlier than Issue Date.
- **Return a Book (Section B):**
  - Fields: Student ID, Book ID, Return Date.
  - Locates the active matching issue record in the array and marks it returned.
  - Restores 1 available copy in the book record without exceeding total copies.

### Screen 2: All Books (Complete Library Catalog)
- Displays the entire book catalog with ID, Title, Author, Total Copies, Available Copies, and Stock Status (`In Stock` / `Out of Stock`).
- **Search:** Search catalog by unique Book ID or Title keyword (case-insensitive substring match).
- **Add New Book:** Collapsible card to register a new book with unique ID, title, author, and quantity.
- **Delete Book:** Removes a book record and shifts remaining array elements left to maintain a gap-free array. Deletion is blocked by Java if any copies are actively borrowed or have active issue records.

### Screen 3: Issued Books (Active Borrowing Records)
- Real-time table of all active issues: Issue ID, Student ID, Student Name, Book ID, Book Title, Issue Date, Expected Return Date, and Dynamic Status badge.
- **Dynamic Status:** Calculated in Java based on dates:
  - `Issued` (active issue, due date has not passed)
  - `Overdue` (active issue, current date is past due date)
- **Direct Return Action:** "Return" button on each active row to check in the book directly with one click.

### Screen 4: Late Fees (Late Fee Management)
- Real-time tracking of overdue book loans and student penalty fee calculations.
- **Summary Metrics Cards:**
  - Total Overdue Books (active issues exceeding due date)
  - Total Students with Pending Fines (unique borrowers with outstanding dues)
  - Total Outstanding Late Fees (sum of unpaid fines in ₹)
  - Total Collected Late Fees (sum of settled fines in ₹)
- **Automatic Late Fee Calculation:**
  - Default rate: ₹5 per overdue day (`Late Fee = Overdue Days × ₹5`).
  - Active unreturned books compare expected return date with current date.
  - Returned books compare expected return date with actual return date.
  - Never charges fees for on-time or early returns.
- **Late Fees Table & Actions:**
  - Complete history: Student ID, Student Name, Book ID, Book Name, Issue Date, Expected Return Date, Actual Return Date, Overdue Days, Late Fee, Payment Status.
  - Interactive search bar (search by student name, student ID, book title, book ID).
  - Status filters (`All Records`, `Pending`, `Paid`).
  - Action button to mark pending late fee as paid with instant balance reconciliation.

### Screen 5: Student Information
- Table of all students registered through the borrowing workflow.
- Shows Student ID, Student Name, and the live count of Currently Issued Books.
- Search field to search students by ID or name substring.
- Students are registered automatically during book issue—no tedious separate registration required.

---

## 3. Technologies Used

| Layer | Technologies |
| :--- | :--- |
| **Frontend** | HTML5 (Semantic admin layout), CSS3 (Navy/blue dashboard theme, responsive flex/grid), Vanilla JavaScript (ES6+, Fetch API, async/await, DOM) |
| **Backend** | Core Java (JDK 8+ / JDK 17 / JDK 21 / JDK 25) |
| **Server** | Built-in JDK HTTP Server (`com.sun.net.httpserver.HttpServer`) |
| **Data Structures** | Fixed-size Java Arrays (`Book[]`, `Student[]`, `IssueRecord[]`) and explicit integer counters |

---

## 4. Project Directory Structure

```text
LibraryManagementSystem/
├── frontend/
│   ├── index.html        # Admin-dashboard layout with persistent sidebar and 4 screens
│   ├── style.css         # Professional navy/slate styling, cards, tables, badges, modal
│   └── script.js         # Single-Page Application (SPA) navigation router and API controllers
├── backend/
│   └── src/
│       ├── Book.java          # Book domain entity (Encapsulation, implements Borrowable)
│       ├── Borrowable.java    # Abstraction interface defining checkout contract
│       ├── IssueRecord.java   # Issue transaction entity holding Student and Book object references
│       ├── Library.java       # Core business logic and fixed-size array management (Zero collections)
│       ├── LibraryApi.java    # HTTP request handler, router, and static file server
│       ├── Main.java          # Entry point, OOP demonstration, and server startup
│       ├── Person.java        # Abstract base class with common human attributes (Inheritance)
│       └── Student.java       # Student entity overriding getRoleDescription() (Polymorphism)
├── README.md             # Project overview and complete documentation
├── OOP_EXPLANATION.md    # In-depth explanation of OOP pillars and design decisions
├── VIVA_QUESTIONS.md     # 15 beginner-friendly viva questions and answers
└── run.sh                # Executable quick-start script
```

---

## 5. How to Compile and Run

### Option 1: Quick-Start Script (Recommended)
Open your terminal in the project directory and execute:
```bash
./run.sh
```

### Option 2: Manual Terminal Commands
1. **Compile all Java source files:**
   ```bash
   javac backend/src/*.java
   ```
2. **Run the Main application:**
   ```bash
   java -cp backend/src Main
   ```

### Accessing the Web Application
Once the server starts, open your web browser and navigate to:
```text
http://localhost:8080
```

---

## 6. Frontend / Backend Architecture & API Endpoints

The frontend and backend communicate exclusively via standard asynchronous HTTP requests (JSON payloads). All authoritative records and business logic remain strictly in the Java backend.

```
+-------------------------------------------------------+
|              Modern Web Browser (UI)                  |
|  index.html  •  style.css  •  script.js (Fetch API)   |
+-------------------------------------------------------+
                           |
             HTTP / JSON (Port 8080)
                           v
+-------------------------------------------------------+
|             Java Built-in HTTP Server                 |
|                   LibraryApi.java                     |
+-------------------------------------------------------+
                           |
                     Method Calls
                           v
+-------------------------------------------------------+
|             Library Business Logic (OOP)              |
|                   Library.java                        |
|  - Book[] books                (Fixed Capacity 50)    |
|  - Student[] students          (Fixed Capacity 50)    |
|  - IssueRecord[] issues        (Fixed Capacity 100)   |
+-------------------------------------------------------+
```

### REST API Endpoints Summary

| HTTP Method | Route | Description |
| :--- | :--- | :--- |
| `GET` | `/` or `/index.html` | Serves the HTML frontend |
| `GET` | `/style.css` | Serves the CSS stylesheet |
| `GET` | `/script.js` | Serves the client-side JavaScript |
| `GET` | `/api/dashboard` | Returns summary numbers (titles, total copies, available, issued) |
| `GET` | `/api/books` | Returns all catalog books |
| `POST` | `/api/books` | Adds a new book to the array |
| `GET` | `/api/books/search?id=...` | Searches books by ID |
| `GET` | `/api/books/search?title=...` | Searches books by title substring |
| `GET` | `/api/books/{id}` | Retrieves a single book by ID |
| `DELETE` | `/api/books/{id}` | Deletes a book (rejected if active issues exist) |
| `GET` | `/api/issues` | Retrieves all active (unreturned) issues |
| `POST` | `/api/issues` | Issues a book to a student |
| `POST` | `/api/returns` | Returns a book by Student ID & Book ID or by Issue ID |
| `GET` | `/api/students` | Retrieves all students with active issue counts |
| `GET` | `/api/students/search?query=...` | Searches students by ID or name |
| `GET` | `/api/latefees` | Retrieves late fee records with summary metrics |
| `POST` | `/api/latefees/pay` | Marks a pending late fee as paid |

---

## 7. Storage Model & Limitations

- **Volatile In-Memory Storage:** All objects (`Book`, `Student`, `IssueRecord`) live in the Java Virtual Machine heap memory. When the application stops, memory is released and data resets to the default sample records.
- **Fixed Capacities:** Arrays are allocated with fixed sizes (Books: 50, Students: 50, Issues: 100). The code checks `count >= capacity` before every insertion.
- **Contiguous Array Shifting:** When a book is deleted, subsequent elements are shifted left to maintain a contiguous array without null gaps.
- **Zero Java Collections:** Strictly conforms to academic assignment rules prohibiting `ArrayList`, `HashMap`, etc.
