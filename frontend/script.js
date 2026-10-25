/**
 * Library Management System - Frontend Controller (Vanilla JavaScript)
 *
 * Responsibilities:
 * - Persistent sidebar navigation between distinct screens without page reloads.
 * - HTTP communication with Core Java backend via standard Fetch API.
 * - Live DOM rendering for Dashboard summary, All Books catalog, Issued Books, and Students.
 * - Client-side usability checks, date pre-population, and dynamic notification alerts.
 */

// API Base URL - empty string indicates same-origin (served directly by Java HttpServer)
const API_BASE = "";

// State tracking
let currentScreen = "dashboard";
let pendingModalAction = null;
let alertTimeout = null;
let currentLateFeeFilter = "all";
let allLateFeeRecords = [];

// ============================================================================
// Initialization
// ============================================================================

document.addEventListener("DOMContentLoaded", () => {
    initNavigation();
    initDatePickers();
    setupEventListeners();

    // Initial data fetch
    loadDashboard();
});

// Set default dates for the Issue Book form
function initDatePickers() {
    const today = new Date();
    const issueDateInput = document.getElementById("issueDate");
    const expectedReturnInput = document.getElementById("issueExpectedReturnDate");
    const returnDateInput = document.getElementById("returnDate");

    const todayStr = formatDate(today);
    if (issueDateInput) {
        issueDateInput.value = todayStr;
    }
    if (returnDateInput) {
        returnDateInput.value = todayStr;
    }

    // Default expected return date to 7 days from today
    const nextWeek = new Date();
    nextWeek.setDate(today.getDate() + 7);
    if (expectedReturnInput) {
        expectedReturnInput.value = formatDate(nextWeek);
    }

    // Populate header compact date display
    const currentDateText = document.getElementById("currentDateText");
    if (currentDateText) {
        const dateOptions = { weekday: "short", day: "numeric", month: "short", year: "numeric" };
        currentDateText.textContent = today.toLocaleDateString("en-US", dateOptions);
    }
}

function formatDate(date) {
    const yyyy = date.getFullYear();
    const mm = String(date.getMonth() + 1).padStart(2, "0");
    const dd = String(date.getDate()).padStart(2, "0");
    return `${yyyy}-${mm}-${dd}`;
}

// ============================================================================
// Navigation Controller (Single Page Application Router)
// ============================================================================

function initNavigation() {
    const navButtons = document.querySelectorAll(".nav-link");
    navButtons.forEach(btn => {
        btn.addEventListener("click", () => {
            const targetScreen = btn.getAttribute("data-screen");
            switchScreen(targetScreen);

            // On mobile, close sidebar after clicking
            const sidebar = document.getElementById("sidebar");
            if (sidebar.classList.contains("mobile-open")) {
                sidebar.classList.remove("mobile-open");
            }
        });
    });

    // Mobile Hamburger Toggle
    const mobileMenuBtn = document.getElementById("mobileMenuBtn");
    if (mobileMenuBtn) {
        mobileMenuBtn.addEventListener("click", () => {
            const sidebar = document.getElementById("sidebar");
            sidebar.classList.toggle("mobile-open");
        });
    }
}

function switchScreen(screenName) {
    currentScreen = screenName;

    // 1. Update navigation link active class
    const navButtons = document.querySelectorAll(".nav-link");
    navButtons.forEach(btn => {
        if (btn.getAttribute("data-screen") === screenName) {
            btn.classList.add("active");
        } else {
            btn.classList.remove("active");
        }
    });

    // 2. Hide all screen views and display target screen
    const screens = document.querySelectorAll(".screen-view");
    screens.forEach(screen => {
        screen.classList.remove("active");
    });

    const activeScreen = document.getElementById(`screen-${screenName}`);
    if (activeScreen) {
        activeScreen.classList.add("active");
    }

    // 3. Trigger screen-specific data load
    if (screenName === "dashboard") {
        loadDashboard();
    } else if (screenName === "books") {
        loadAllBooks();
    } else if (screenName === "issued") {
        loadIssuedBooks();
    } else if (screenName === "latefees") {
        loadLateFees();
    } else if (screenName === "students") {
        loadStudents();
    }
}

// ============================================================================
// Event Listeners Setup
// ============================================================================

function setupEventListeners() {
    // Screen 1: Dashboard Operations
    const refreshDashboardBtn = document.getElementById("refreshDashboardBtn");
    if (refreshDashboardBtn) {
        refreshDashboardBtn.addEventListener("click", () => {
            loadDashboard();
            showAlert("Dashboard metrics refreshed.", "info");
        });
    }

    const issueBookForm = document.getElementById("issueBookForm");
    if (issueBookForm) {
        issueBookForm.addEventListener("submit", handleIssueBookSubmit);
    }

    const returnBookForm = document.getElementById("returnBookForm");
    if (returnBookForm) {
        returnBookForm.addEventListener("submit", handleReturnBookSubmit);
    }

    // Screen 2: All Books
    const toggleAddBookCardBtn = document.getElementById("toggleAddBookCardBtn");
    const closeAddBookCardBtn = document.getElementById("closeAddBookCardBtn");
    const addBookCard = document.getElementById("addBookCard");
    const addBookForm = document.getElementById("addBookForm");

    if (toggleAddBookCardBtn && addBookCard) {
        toggleAddBookCardBtn.addEventListener("click", () => {
            addBookCard.classList.toggle("hidden");
            const isHidden = addBookCard.classList.contains("hidden");
            document.getElementById("toggleAddBookText").textContent = isHidden ? "➕ Add New Book" : "✖ Close Form";
        });
    }

    if (closeAddBookCardBtn && addBookCard) {
        closeAddBookCardBtn.addEventListener("click", () => {
            addBookCard.classList.add("hidden");
            document.getElementById("toggleAddBookText").textContent = "➕ Add New Book";
        });
    }

    if (addBookForm) {
        addBookForm.addEventListener("submit", handleAddBookSubmit);
    }

    const refreshBooksBtn = document.getElementById("refreshBooksBtn");
    if (refreshBooksBtn) {
        refreshBooksBtn.addEventListener("click", () => {
            loadAllBooks();
            showAlert("Book catalog refreshed.", "info");
        });
    }

    const bookSearchBtn = document.getElementById("bookSearchBtn");
    const bookSearchInput = document.getElementById("bookSearchInput");
    const bookShowAllBtn = document.getElementById("bookShowAllBtn");

    if (bookSearchBtn) {
        bookSearchBtn.addEventListener("click", handleSearchBooks);
    }
    if (bookSearchInput) {
        bookSearchInput.addEventListener("keypress", (e) => {
            if (e.key === "Enter") {
                e.preventDefault();
                handleSearchBooks();
            }
        });
    }
    if (bookShowAllBtn) {
        bookShowAllBtn.addEventListener("click", () => {
            if (bookSearchInput) bookSearchInput.value = "";
            loadAllBooks();
            showAlert("Displaying complete library catalog.", "info");
        });
    }

    // Screen 3: Issued Books
    const refreshIssuedBtn = document.getElementById("refreshIssuedBtn");
    if (refreshIssuedBtn) {
        refreshIssuedBtn.addEventListener("click", () => {
            loadIssuedBooks();
            showAlert("Active issued books refreshed.", "info");
        });
    }

    // Screen 4: Students
    const refreshStudentsBtn = document.getElementById("refreshStudentsBtn");
    if (refreshStudentsBtn) {
        refreshStudentsBtn.addEventListener("click", () => {
            loadStudents();
            showAlert("Student records refreshed.", "info");
        });
    }

    const studentSearchBtn = document.getElementById("studentSearchBtn");
    const studentSearchInput = document.getElementById("studentSearchInput");
    const studentShowAllBtn = document.getElementById("studentShowAllBtn");

    if (studentSearchBtn) {
        studentSearchBtn.addEventListener("click", handleSearchStudents);
    }
    if (studentSearchInput) {
        studentSearchInput.addEventListener("keypress", (e) => {
            if (e.key === "Enter") {
                e.preventDefault();
                handleSearchStudents();
            }
        });
    }
    if (studentShowAllBtn) {
        studentShowAllBtn.addEventListener("click", () => {
            if (studentSearchInput) studentSearchInput.value = "";
            loadStudents();
            showAlert("Displaying all registered students.", "info");
        });
    }

    // Screen: Late Fees
    const refreshLateFeesBtn = document.getElementById("refreshLateFeesBtn");
    if (refreshLateFeesBtn) {
        refreshLateFeesBtn.addEventListener("click", () => {
            loadLateFees();
            showAlert("Late fee records refreshed.", "info");
        });
    }

    const lateFeeSearchBtn = document.getElementById("lateFeeSearchBtn");
    const lateFeeSearchInput = document.getElementById("lateFeeSearchInput");
    const lateFeeResetBtn = document.getElementById("lateFeeResetBtn");

    if (lateFeeSearchBtn) {
        lateFeeSearchBtn.addEventListener("click", handleSearchLateFees);
    }
    if (lateFeeSearchInput) {
        lateFeeSearchInput.addEventListener("keypress", (e) => {
            if (e.key === "Enter") {
                e.preventDefault();
                handleSearchLateFees();
            }
        });
    }
    if (lateFeeResetBtn) {
        lateFeeResetBtn.addEventListener("click", () => {
            if (lateFeeSearchInput) lateFeeSearchInput.value = "";
            setLateFeeFilter("all");
            loadLateFees();
            showAlert("Displaying all late fee records.", "info");
        });
    }

    const filterAllBtn = document.getElementById("filterLateFeeAll");
    const filterPendingBtn = document.getElementById("filterLateFeePending");
    const filterPaidBtn = document.getElementById("filterLateFeePaid");

    if (filterAllBtn) {
        filterAllBtn.addEventListener("click", () => setLateFeeFilter("all"));
    }
    if (filterPendingBtn) {
        filterPendingBtn.addEventListener("click", () => setLateFeeFilter("pending"));
    }
    if (filterPaidBtn) {
        filterPaidBtn.addEventListener("click", () => setLateFeeFilter("paid"));
    }

    // Modal Confirmation Handlers
    const modalCancelBtn = document.getElementById("modalCancelBtn");
    const modalConfirmBtn = document.getElementById("modalConfirmBtn");

    if (modalCancelBtn) {
        modalCancelBtn.addEventListener("click", closeModal);
    }
    if (modalConfirmBtn) {
        modalConfirmBtn.addEventListener("click", () => {
            if (typeof pendingModalAction === "function") {
                pendingModalAction();
            }
            closeModal();
        });
    }

    // Global Alert Close Button
    const alertCloseBtn = document.getElementById("alertCloseBtn");
    if (alertCloseBtn) {
        alertCloseBtn.addEventListener("click", hideAlert);
    }
}

// ============================================================================
// Screen 1: Dashboard / Issue & Return Controllers
// ============================================================================

async function loadDashboard() {
    try {
        const response = await fetch(`${API_BASE}/api/dashboard`);
        if (!response.ok) {
            throw new Error(`Server returned HTTP ${response.status}`);
        }

        const data = await response.json();
        if (data.success) {
            document.getElementById("statTotalTitles").textContent = data.totalTitles;
            document.getElementById("statTotalCopies").textContent = data.totalCopies;
            document.getElementById("statAvailableCopies").textContent = data.availableCopies;
            document.getElementById("statIssuedCopies").textContent = data.issuedCopies;
        }
    } catch (error) {
        console.error("Error loading dashboard metrics:", error);
        showAlert("Failed to connect to Java backend. Is the server running?", "error");
    }
}

async function handleIssueBookSubmit(e) {
    e.preventDefault();

    const studentId = document.getElementById("issueStudentId").value.trim();
    const studentName = document.getElementById("issueStudentName").value.trim();
    const bookId = document.getElementById("issueBookId").value.trim();
    const issueDate = document.getElementById("issueDate").value.trim();
    const expectedReturnDate = document.getElementById("issueExpectedReturnDate").value.trim();

    // Client-side validations
    if (!studentId) {
        showAlert("Please enter a Student ID.", "error");
        document.getElementById("issueStudentId").focus();
        return;
    }
    if (!studentName) {
        showAlert("Please enter the Student Name.", "error");
        document.getElementById("issueStudentName").focus();
        return;
    }
    if (!bookId) {
        showAlert("Please enter the Book ID.", "error");
        document.getElementById("issueBookId").focus();
        return;
    }
    if (!issueDate) {
        showAlert("Please specify an Issue Date.", "error");
        return;
    }
    if (!expectedReturnDate) {
        showAlert("Please specify an Expected Return Date.", "error");
        return;
    }

    if (expectedReturnDate < issueDate) {
        showAlert("Expected return date cannot be earlier than the issue date.", "error");
        document.getElementById("issueExpectedReturnDate").focus();
        return;
    }

    const payload = {
        studentId: studentId,
        studentName: studentName,
        bookId: bookId,
        issueDate: issueDate,
        expectedReturnDate: expectedReturnDate
    };

    try {
        const response = await fetch(`${API_BASE}/api/issues`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });

        const result = await response.json();
        if (response.ok && result.success) {
            showAlert(result.message || "Book issued successfully!", "success");
            document.getElementById("issueBookForm").reset();
            initDatePickers();
            loadDashboard();
        } else {
            showAlert(result.message || "Failed to issue book.", "error");
        }
    } catch (error) {
        console.error("Error issuing book:", error);
        showAlert("Network error connecting to Java server.", "error");
    }
}

async function handleReturnBookSubmit(e) {
    e.preventDefault();

    const studentId = document.getElementById("returnStudentId").value.trim();
    const bookId = document.getElementById("returnBookId").value.trim();
    const returnDate = document.getElementById("returnDate").value.trim();

    if (!studentId) {
        showAlert("Please enter the Student ID.", "error");
        document.getElementById("returnStudentId").focus();
        return;
    }
    if (!bookId) {
        showAlert("Please enter the Book ID.", "error");
        document.getElementById("returnBookId").focus();
        return;
    }

    const payload = {
        studentId: studentId,
        bookId: bookId,
        returnDate: returnDate || formatDate(new Date())
    };

    try {
        const response = await fetch(`${API_BASE}/api/returns`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });

        const result = await response.json();
        if (response.ok && result.success) {
            showAlert(result.message || "Book returned successfully!", "success");
            document.getElementById("returnBookForm").reset();
            initDatePickers();
            loadDashboard();
            if (currentScreen === "latefees") {
                loadLateFees();
            }
        } else {
            showAlert(result.message || "Failed to return book.", "error");
        }
    } catch (error) {
        console.error("Error returning book:", error);
        showAlert("Network error connecting to Java server.", "error");
    }
}

// ============================================================================
// Screen 2: All Books Catalog Controllers
// ============================================================================

async function loadAllBooks() {
    try {
        const response = await fetch(`${API_BASE}/api/books`);
        if (!response.ok) {
            throw new Error(`Server returned HTTP ${response.status}`);
        }

        const result = await response.json();
        if (result.success && Array.isArray(result.data)) {
            renderBooksTable(result.data);
            const countPill = document.getElementById("catalogCountPill");
            if (countPill) {
                countPill.textContent = `${result.data.length} Book${result.data.length === 1 ? "" : "s"}`;
            }
        } else {
            renderBooksTable([]);
        }
    } catch (error) {
        console.error("Error loading books:", error);
        showAlert("Failed to retrieve books catalog from Java backend.", "error");
    }
}

function renderBooksTable(books) {
    const tableBody = document.getElementById("booksTableBody");
    const tableWrapper = document.getElementById("booksTableWrapper");
    const emptyState = document.getElementById("booksEmptyState");

    tableBody.innerHTML = "";

    if (!books || books.length === 0) {
        tableWrapper.style.display = "none";
        emptyState.classList.remove("hidden");
        return;
    }

    tableWrapper.style.display = "block";
    emptyState.classList.add("hidden");

    books.forEach(book => {
        const tr = document.createElement("tr");

        const isAvailable = book.availableQuantity > 0;
        const statusBadge = isAvailable
            ? `<span class="badge badge-success">In Stock (${book.availableQuantity})</span>`
            : `<span class="badge badge-danger">Out of Stock</span>`;

        tr.innerHTML = `
            <td><span class="id-tag">${escapeHtml(book.id)}</span></td>
            <td><strong>${escapeHtml(book.title)}</strong></td>
            <td>${escapeHtml(book.author)}</td>
            <td class="text-center">${book.totalQuantity}</td>
            <td class="text-center">${book.availableQuantity}</td>
            <td class="text-center">${statusBadge}</td>
            <td class="text-center">
                <button type="button" class="btn btn-danger btn-sm" onclick="promptDeleteBook('${escapeJsString(book.id)}', '${escapeJsString(book.title)}')">
                    <span>🗑️ Delete</span>
                </button>
            </td>
        `;
        tableBody.appendChild(tr);
    });
}

async function handleAddBookSubmit(e) {
    e.preventDefault();

    const id = document.getElementById("bookId").value.trim();
    const title = document.getElementById("bookTitle").value.trim();
    const author = document.getElementById("bookAuthor").value.trim();
    const quantityStr = document.getElementById("bookQuantity").value.trim();

    if (!id) {
        showAlert("Book ID is required.", "error");
        document.getElementById("bookId").focus();
        return;
    }
    if (id.startsWith("-")) {
        showAlert("Book ID cannot be negative.", "error");
        document.getElementById("bookId").focus();
        return;
    }
    if (!title) {
        showAlert("Book Title is required.", "error");
        document.getElementById("bookTitle").focus();
        return;
    }
    if (!author) {
        showAlert("Author Name is required.", "error");
        document.getElementById("bookAuthor").focus();
        return;
    }

    const quantity = parseInt(quantityStr, 10);
    if (isNaN(quantity) || quantity <= 0) {
        showAlert("Total quantity must be a positive integer greater than zero.", "error");
        document.getElementById("bookQuantity").focus();
        return;
    }

    const payload = {
        id: id,
        title: title,
        author: author,
        totalQuantity: quantity
    };

    try {
        const response = await fetch(`${API_BASE}/api/books`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });

        const result = await response.json();
        if (response.ok && result.success) {
            showAlert(result.message || "Book added successfully!", "success");
            document.getElementById("addBookForm").reset();
            document.getElementById("addBookCard").classList.add("hidden");
            document.getElementById("toggleAddBookText").textContent = "➕ Add New Book";
            loadAllBooks();
            loadDashboard();
        } else {
            showAlert(result.message || "Failed to add book.", "error");
        }
    } catch (error) {
        console.error("Error adding book:", error);
        showAlert("Network error connecting to Java server.", "error");
    }
}

async function handleSearchBooks() {
    const query = document.getElementById("bookSearchInput").value.trim();
    if (!query) {
        showAlert("Please enter a Book ID or Title keyword to search.", "error");
        document.getElementById("bookSearchInput").focus();
        return;
    }

    try {
        // Search by Title first, then ID
        const response = await fetch(`${API_BASE}/api/books/search?title=${encodeURIComponent(query)}`);
        const result = await response.json();

        if (response.ok && result.success && result.data.length > 0) {
            renderBooksTable(result.data);
            showAlert(result.message, "success");
        } else {
            // Try ID search fallback
            const idResponse = await fetch(`${API_BASE}/api/books/search?id=${encodeURIComponent(query)}`);
            const idResult = await idResponse.json();

            if (idResponse.ok && idResult.success && idResult.data.length > 0) {
                renderBooksTable(idResult.data);
                showAlert(idResult.message, "success");
            } else {
                renderBooksTable([]);
                document.getElementById("booksEmptyMessage").textContent = `No book records match "${query}". Click "Show All Books" to restore catalog.`;
                showAlert(`No books found matching "${query}".`, "error");
            }
        }
    } catch (error) {
        console.error("Error searching books:", error);
        showAlert("Network error during book search.", "error");
    }
}

window.promptDeleteBook = function(bookId, bookTitle) {
    showModal(
        "Delete Book Record",
        `Are you sure you want to delete "${bookTitle}" (ID: ${bookId})?\n\nThis book will be permanently removed from the Java array storage. If any active issues exist, Java business rules will reject deletion.`,
        async () => {
            try {
                const response = await fetch(`${API_BASE}/api/books/${encodeURIComponent(bookId)}`, {
                    method: "DELETE"
                });
                const result = await response.json();

                if (response.ok && result.success) {
                    showAlert(result.message || `Book "${bookTitle}" was deleted.`, "success");
                    loadAllBooks();
                    loadDashboard();
                } else {
                    showAlert(result.message || "Failed to delete book.", "error");
                }
            } catch (error) {
                console.error("Error deleting book:", error);
                showAlert("Network error deleting book.", "error");
            }
        }
    );
};

// ============================================================================
// Screen 3: Issued Books Controllers
// ============================================================================

async function loadIssuedBooks() {
    try {
        const response = await fetch(`${API_BASE}/api/issues`);
        if (!response.ok) {
            throw new Error(`Server returned HTTP ${response.status}`);
        }

        const result = await response.json();
        if (result.success && Array.isArray(result.data)) {
            renderIssuedTable(result.data);
            const countPill = document.getElementById("issuedCountPill");
            if (countPill) {
                countPill.textContent = `${result.data.length} Active Issue${result.data.length === 1 ? "" : "s"}`;
            }
        } else {
            renderIssuedTable([]);
        }
    } catch (error) {
        console.error("Error loading issued books:", error);
        showAlert("Failed to retrieve issued books from Java backend.", "error");
    }
}

function renderIssuedTable(issues) {
    const tableBody = document.getElementById("issuedTableBody");
    const tableWrapper = document.getElementById("issuedTableWrapper");
    const emptyState = document.getElementById("issuedEmptyState");

    tableBody.innerHTML = "";

    if (!issues || issues.length === 0) {
        tableWrapper.style.display = "none";
        emptyState.classList.remove("hidden");
        return;
    }

    tableWrapper.style.display = "block";
    emptyState.classList.add("hidden");

    issues.forEach(issue => {
        const tr = document.createElement("tr");

        let statusBadge;
        if (issue.status === "Overdue") {
            statusBadge = `<span class="badge badge-danger">⚠️ Overdue</span>`;
        } else {
            statusBadge = `<span class="badge badge-primary">📖 Issued</span>`;
        }

        tr.innerHTML = `
            <td><span class="id-tag">${escapeHtml(issue.issueId)}</span></td>
            <td><span class="id-tag">${escapeHtml(issue.studentId)}</span></td>
            <td><strong>${escapeHtml(issue.studentName)}</strong></td>
            <td><span class="id-tag">${escapeHtml(issue.bookId)}</span></td>
            <td>${escapeHtml(issue.bookTitle)}</td>
            <td>${escapeHtml(issue.issueDate)}</td>
            <td>${escapeHtml(issue.expectedReturnDate)}</td>
            <td class="text-center">${statusBadge}</td>
            <td class="text-center">
                <button type="button" class="btn btn-success btn-sm" onclick="promptDirectReturn('${escapeJsString(issue.issueId)}', '${escapeJsString(issue.bookTitle)}', '${escapeJsString(issue.studentName)}')">
                    <span>📥 Return</span>
                </button>
            </td>
        `;
        tableBody.appendChild(tr);
    });
}

window.promptDirectReturn = function(issueId, bookTitle, studentName) {
    showModal(
        "Return Borrowed Book",
        `Confirm return for "${bookTitle}" borrowed by ${studentName} (Issue ID: ${issueId})?\n\nThis will mark the issue record as returned and increase available stock by 1 copy.`,
        async () => {
            try {
                const response = await fetch(`${API_BASE}/api/returns`, {
                    method: "POST",
                    headers: { "Content-Type": "application/json" },
                    body: JSON.stringify({ issueId: issueId, returnDate: formatDate(new Date()) })
                });

                const result = await response.json();
                if (response.ok && result.success) {
                    showAlert(result.message || "Book returned successfully!", "success");
                    loadIssuedBooks();
                    loadDashboard();
                    if (currentScreen === "latefees") {
                        loadLateFees();
                    }
                } else {
                    showAlert(result.message || "Failed to return book.", "error");
                }
            } catch (error) {
                console.error("Error returning book directly:", error);
                showAlert("Network error during book return.", "error");
            }
        }
    );
};

// ============================================================================
// Screen 4: Student Information Controllers
// ============================================================================

async function loadStudents() {
    try {
        const response = await fetch(`${API_BASE}/api/students`);
        if (!response.ok) {
            throw new Error(`Server returned HTTP ${response.status}`);
        }

        const result = await response.json();
        if (result.success && Array.isArray(result.data)) {
            renderStudentsTable(result.data);
            const countPill = document.getElementById("studentCountPill");
            if (countPill) {
                countPill.textContent = `${result.data.length} Student${result.data.length === 1 ? "" : "s"}`;
            }
        } else {
            renderStudentsTable([]);
        }
    } catch (error) {
        console.error("Error loading students:", error);
        showAlert("Failed to retrieve students from Java backend.", "error");
    }
}

function renderStudentsTable(students) {
    const tableBody = document.getElementById("studentsTableBody");
    const tableWrapper = document.getElementById("studentsTableWrapper");
    const emptyState = document.getElementById("studentsEmptyState");

    tableBody.innerHTML = "";

    if (!students || students.length === 0) {
        tableWrapper.style.display = "none";
        emptyState.classList.remove("hidden");
        return;
    }

    tableWrapper.style.display = "block";
    emptyState.classList.add("hidden");

    students.forEach(student => {
        const tr = document.createElement("tr");

        const issueCount = student.activeIssuesCount || 0;
        const countBadge = issueCount > 0
            ? `<span class="badge badge-warning">${issueCount} Book${issueCount === 1 ? "" : "s"} Issued</span>`
            : `<span class="badge badge-info">0 Books (Clear)</span>`;

        tr.innerHTML = `
            <td><span class="id-tag">${escapeHtml(student.id)}</span></td>
            <td><strong>${escapeHtml(student.name)}</strong></td>
            <td class="text-center">${countBadge}</td>
        `;
        tableBody.appendChild(tr);
    });
}

async function handleSearchStudents() {
    const query = document.getElementById("studentSearchInput").value.trim();
    if (!query) {
        showAlert("Please enter a Student ID or Name to search.", "error");
        document.getElementById("studentSearchInput").focus();
        return;
    }

    try {
        const response = await fetch(`${API_BASE}/api/students/search?query=${encodeURIComponent(query)}`);
        const result = await response.json();

        if (response.ok && result.success && result.data.length > 0) {
            renderStudentsTable(result.data);
            showAlert(`Found ${result.data.length} matching student(s).`, "success");
        } else {
            renderStudentsTable([]);
            showAlert(`No student found matching "${query}".`, "error");
        }
    } catch (error) {
        console.error("Error searching students:", error);
        showAlert("Network error during student search.", "error");
    }
}

// ============================================================================
// Screen: Late Fees Controllers
// ============================================================================

async function loadLateFees() {
    try {
        const response = await fetch(`${API_BASE}/api/latefees`);
        if (!response.ok) {
            throw new Error(`Server returned HTTP ${response.status}`);
        }

        const result = await response.json();
        if (result.success) {
            // Update summary metric cards
            const overdueElem = document.getElementById("statOverdueBooks");
            const studentsElem = document.getElementById("statStudentsPendingFines");
            const outstandingElem = document.getElementById("statOutstandingFees");
            const collectedElem = document.getElementById("statCollectedFees");

            if (overdueElem) overdueElem.textContent = result.totalOverdueBooks !== undefined ? result.totalOverdueBooks : 0;
            if (studentsElem) studentsElem.textContent = result.totalStudentsWithPendingFines !== undefined ? result.totalStudentsWithPendingFines : 0;
            if (outstandingElem) outstandingElem.textContent = `₹${result.totalOutstandingFees !== undefined ? result.totalOutstandingFees : 0}`;
            if (collectedElem) collectedElem.textContent = `₹${result.totalCollectedFees !== undefined ? result.totalCollectedFees : 0}`;

            allLateFeeRecords = Array.isArray(result.data) ? result.data : [];
            filterAndRenderLateFeesTable();
        } else {
            allLateFeeRecords = [];
            filterAndRenderLateFeesTable();
        }
    } catch (error) {
        console.error("Error loading late fee records:", error);
        showAlert("Failed to retrieve late fee records from Java backend.", "error");
    }
}

function setLateFeeFilter(filter) {
    currentLateFeeFilter = filter;

    const filterAllBtn = document.getElementById("filterLateFeeAll");
    const filterPendingBtn = document.getElementById("filterLateFeePending");
    const filterPaidBtn = document.getElementById("filterLateFeePaid");

    if (filterAllBtn) filterAllBtn.classList.toggle("active", filter === "all");
    if (filterPendingBtn) filterPendingBtn.classList.toggle("active", filter === "pending");
    if (filterPaidBtn) filterPaidBtn.classList.toggle("active", filter === "paid");

    filterAndRenderLateFeesTable();
}

function handleSearchLateFees() {
    filterAndRenderLateFeesTable();
    const searchInput = document.getElementById("lateFeeSearchInput");
    const query = searchInput ? searchInput.value.trim() : "";
    if (query) {
        showAlert(`Filtered late fee records matching "${query}".`, "info");
    }
}

function filterAndRenderLateFeesTable() {
    const tableBody = document.getElementById("lateFeeTableBody");
    const tableWrapper = document.getElementById("lateFeeTableWrapper");
    const emptyState = document.getElementById("lateFeeEmptyState");
    const countPill = document.getElementById("lateFeeCountPill");
    const searchInput = document.getElementById("lateFeeSearchInput");
    const query = searchInput ? searchInput.value.trim().toLowerCase() : "";

    if (!tableBody) return;
    tableBody.innerHTML = "";

    // Apply Status Filter and Search Query
    const filtered = allLateFeeRecords.filter(rec => {
        // Status filter: pending, paid, all
        if (currentLateFeeFilter === "pending" && rec.paymentStatus !== "Pending") {
            return false;
        }
        if (currentLateFeeFilter === "paid" && rec.paymentStatus !== "Paid") {
            return false;
        }

        // Search query: student name, student ID, book name, book ID
        if (query) {
            const sName = (rec.studentName || "").toLowerCase();
            const sId = (rec.studentId || "").toLowerCase();
            const bTitle = (rec.bookTitle || "").toLowerCase();
            const bId = (rec.bookId || "").toLowerCase();
            const iId = (rec.issueId || "").toLowerCase();
            return sName.includes(query) || sId.includes(query) || bTitle.includes(query) || bId.includes(query) || iId.includes(query);
        }

        return true;
    });

    if (countPill) {
        countPill.textContent = `${filtered.length} Record${filtered.length === 1 ? "" : "s"}`;
    }

    if (filtered.length === 0) {
        if (tableWrapper) tableWrapper.style.display = "none";
        if (emptyState) {
            emptyState.classList.remove("hidden");
            const emptyDesc = document.getElementById("lateFeeEmptyMessage");
            if (emptyDesc) {
                if (query) {
                    emptyDesc.textContent = `No late fee records match "${escapeHtml(query)}". Click "Show All" to restore records.`;
                } else if (currentLateFeeFilter === "pending") {
                    emptyDesc.textContent = "There are no pending late fees! All borrower accounts are clear.";
                } else if (currentLateFeeFilter === "paid") {
                    emptyDesc.textContent = "No paid late fee history found.";
                } else {
                    emptyDesc.textContent = "There are no overdue books or pending late fees. All books are returned or on schedule!";
                }
            }
        }
        return;
    }

    if (tableWrapper) tableWrapper.style.display = "block";
    if (emptyState) emptyState.classList.add("hidden");

    filtered.forEach(rec => {
        const tr = document.createElement("tr");

        const isPaid = rec.paymentStatus === "Paid";
        const statusBadge = isPaid
            ? `<span class="badge badge-success">✓ Paid</span>`
            : `<span class="badge badge-danger">⚠️ Pending</span>`;

        const actualReturnDisplay = rec.actualReturnDate
            ? `<span class="id-tag">${escapeHtml(rec.actualReturnDate)}</span>`
            : `<span style="color:var(--text-muted);font-style:italic;">Not Returned</span>`;

        const actionButton = isPaid
            ? `<button type="button" class="btn btn-secondary btn-sm" disabled style="opacity:0.6;cursor:not-allowed;" title="Payment has already been collected">
                   <span>Settled</span>
               </button>`
            : `<button type="button" class="btn btn-primary btn-sm" onclick="promptPayLateFee('${escapeJsString(rec.issueId)}', '${escapeJsString(rec.studentName)}', '${escapeJsString(rec.bookTitle)}', ${rec.lateFee})">
                   <span>💳 Pay Fee</span>
               </button>`;

        tr.innerHTML = `
            <td class="col-student-id"><span class="id-tag">${escapeHtml(rec.studentId)}</span></td>
            <td class="col-student-name"><strong>${escapeHtml(rec.studentName)}</strong></td>
            <td class="col-book-id"><span class="id-tag">${escapeHtml(rec.bookId)}</span></td>
            <td class="col-book-title">${escapeHtml(rec.bookTitle)}</td>
            <td class="col-date">${escapeHtml(rec.issueDate)}</td>
            <td class="col-date">${escapeHtml(rec.expectedReturnDate)}</td>
            <td class="col-date">${actualReturnDisplay}</td>
            <td class="col-overdue text-center"><span class="overdue-days-pill">${rec.overdueDays} day${rec.overdueDays === 1 ? "" : "s"}</span></td>
            <td class="col-fee text-center"><span class="fee-amount">₹${rec.lateFee}</span></td>
            <td class="col-status text-center">${statusBadge}</td>
            <td class="col-action text-center">${actionButton}</td>
        `;
        tableBody.appendChild(tr);
    });
}

window.promptPayLateFee = function(issueId, studentName, bookTitle, feeAmount) {
    showModal(
        "Collect Late Fee Payment",
        `Confirm payment collection of ₹${feeAmount} from ${studentName} for "${bookTitle}" (Issue ID: ${issueId})?\n\nThis will record the payment status as Paid, increment collected fines, and clear outstanding dues for this record.`,
        async () => {
            try {
                const response = await fetch(`${API_BASE}/api/latefees/pay`, {
                    method: "POST",
                    headers: { "Content-Type": "application/json" },
                    body: JSON.stringify({ issueId: issueId })
                });

                const result = await response.json();
                if (response.ok && result.success) {
                    showAlert(result.message || `Late fee of ₹${feeAmount} marked as Paid!`, "success");
                    loadLateFees();
                    loadDashboard();
                } else {
                    showAlert(result.message || "Failed to process payment.", "error");
                }
            } catch (error) {
                console.error("Error processing payment:", error);
                showAlert("Network error connecting to Java server.", "error");
            }
        }
    );
};

// ============================================================================
// Modal Dialog Utility
// ============================================================================

function showModal(title, message, confirmCallback) {
    const modal = document.getElementById("confirmModal");
    const modalTitle = document.getElementById("modalTitle");
    const modalMessage = document.getElementById("modalMessage");

    modalTitle.textContent = title;
    modalMessage.textContent = message;
    pendingModalAction = confirmCallback;

    modal.classList.remove("hidden");
}

function closeModal() {
    const modal = document.getElementById("confirmModal");
    modal.classList.add("hidden");
    pendingModalAction = null;
}

// ============================================================================
// Notification Alert Utilities
// ============================================================================

function showAlert(message, type = "info", durationMs = 5000) {
    if (alertTimeout) {
        clearTimeout(alertTimeout);
        alertTimeout = null;
    }

    const alertBox = document.getElementById("alertBox");
    const alertMessage = document.getElementById("alertMessage");
    const alertIcon = document.getElementById("alertIcon");

    alertBox.className = `alert alert-${type}`;
    alertMessage.textContent = message;

    if (type === "success") {
        alertIcon.textContent = "✅";
    } else if (type === "error") {
        alertIcon.textContent = "⚠️";
    } else {
        alertIcon.textContent = "ℹ️";
    }

    alertBox.classList.remove("hidden");

    if (durationMs > 0) {
        alertTimeout = setTimeout(() => {
            hideAlert();
        }, durationMs);
    }
}

function hideAlert() {
    const alertBox = document.getElementById("alertBox");
    alertBox.classList.add("hidden");
    if (alertTimeout) {
        clearTimeout(alertTimeout);
        alertTimeout = null;
    }
}

// Escape HTML for XSS prevention in table rendering
function escapeHtml(str) {
    if (str === null || str === undefined) return "";
    return String(str)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#39;");
}

// Escape JavaScript string parameters inside onclick
function escapeJsString(str) {
    if (!str) return "";
    return String(str)
        .replace(/\\/g, "\\\\")
        .replace(/'/g, "\\'")
        .replace(/"/g, "\\\"");
}
