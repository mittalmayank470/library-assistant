import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Handles HTTP requests and responses for the Library Management System.
 * Connects the web frontend to the Library business logic.
 *
 * Adheres strictly to requirements:
 * - Uses NO Java collections.
 * - Delegates all business logic to Library.
 * - Serves frontend static files (HTML, CSS, JS) from the filesystem.
 * - Validates inputs and returns standard HTTP status codes and JSON messages.
 */
public class LibraryApi implements HttpHandler {

    private final Library library;
    private final File frontendDir;

    public LibraryApi(Library library, File frontendDir) {
        this.library = library;
        this.frontendDir = frontendDir;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // Add CORS headers to support both same-origin and file/custom origin requests
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");

        String method = exchange.getRequestMethod().toUpperCase();
        if ("OPTIONS".equals(method)) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        String path = exchange.getRequestURI().getPath();

        try {
            if (path.startsWith("/api/books")) {
                handleBooksRoute(exchange, method, path);
            } else if (path.equals("/api/dashboard")) {
                handleDashboardRoute(exchange, method);
            } else if (path.startsWith("/api/issues")) {
                handleIssuesRoute(exchange, method, path);
            } else if (path.startsWith("/api/returns")) {
                handleReturnsRoute(exchange, method, path);
            } else if (path.startsWith("/api/students")) {
                handleStudentsRoute(exchange, method, path);
            } else if (path.startsWith("/api/latefees")) {
                handleLateFeesRoute(exchange, method, path);
            } else {
                handleStaticFileRoute(exchange, path);
            }
        } catch (Exception ex) {
            System.err.println("[API Error] " + ex.getMessage());
            sendJsonResponse(exchange, 500, "{\"success\":false,\"message\":\"Internal server error: "
                    + escapeJson(ex.getMessage()) + "\"}");
        }
    }

    // =========================================================================
    // Books API Routes
    // =========================================================================

    private void handleBooksRoute(HttpExchange exchange, String method, String path) throws IOException {
        // 1. Search books: GET /api/books/search?id=... or GET /api/books/search?title=...
        if (path.equals("/api/books/search")) {
            if ("GET".equals(method)) {
                handleSearchBooks(exchange);
            } else {
                sendJsonResponse(exchange, 405, "{\"success\":false,\"message\":\"Method Not Allowed\"}");
            }
            return;
        }

        // 2. Collection route: /api/books
        if (path.equals("/api/books") || path.equals("/api/books/")) {
            if ("GET".equals(method)) {
                handleGetAllBooks(exchange);
            } else if ("POST".equals(method)) {
                handleAddBook(exchange);
            } else if ("DELETE".equals(method)) {
                handleDeleteBookByQuery(exchange);
            } else {
                sendJsonResponse(exchange, 405, "{\"success\":false,\"message\":\"Method Not Allowed\"}");
            }
            return;
        }

        // 3. Item route: DELETE /api/books/{id} or GET /api/books/{id}
        if (path.startsWith("/api/books/")) {
            String bookId = path.substring("/api/books/".length()).trim();
            if ("DELETE".equals(method)) {
                handleDeleteBook(exchange, bookId);
            } else if ("GET".equals(method)) {
                handleGetBookById(exchange, bookId);
            } else {
                sendJsonResponse(exchange, 405, "{\"success\":false,\"message\":\"Method Not Allowed\"}");
            }
            return;
        }

        sendJsonResponse(exchange, 404, "{\"success\":false,\"message\":\"Book endpoint not found\"}");
    }

    private void handleAddBook(HttpExchange exchange) throws IOException {
        String body = readRequestBody(exchange);
        if (body.isEmpty()) {
            sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Request body cannot be empty.\"}");
            return;
        }

        String id = extractJsonString(body, "id");
        String title = extractJsonString(body, "title");
        String author = extractJsonString(body, "author");
        String totalQuantityStr = extractJsonValue(body, "totalQuantity");

        // Input validation on backend
        if (id == null || id.trim().isEmpty()) {
            sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Book ID is required.\"}");
            return;
        }
        if (id.trim().startsWith("-")) {
            sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Book ID cannot be negative.\"}");
            return;
        }
        if (title == null || title.trim().isEmpty()) {
            sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Book title is required and cannot be empty.\"}");
            return;
        }
        if (author == null || author.trim().isEmpty()) {
            sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Author name is required and cannot be empty.\"}");
            return;
        }

        int totalQuantity;
        try {
            if (totalQuantityStr == null || totalQuantityStr.trim().isEmpty()) {
                sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Total quantity is required.\"}");
                return;
            }
            totalQuantity = Integer.parseInt(totalQuantityStr.trim());
            if (totalQuantity <= 0) {
                sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Total quantity must be a positive integer greater than 0.\"}");
                return;
            }
        } catch (NumberFormatException e) {
            sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Total quantity must be a valid numeric integer.\"}");
            return;
        }

        // Call Library business logic
        try {
            Book newBook = new Book(id, title, author, totalQuantity);
            library.addBook(newBook);
            sendJsonResponse(exchange, 201, "{\"success\":true,\"message\":\"Book '"
                    + escapeJson(newBook.getTitle()) + "' added successfully!\",\"data\":" + newBook.toJson() + "}");
        } catch (IllegalStateException ex) {
            sendJsonResponse(exchange, 409, "{\"success\":false,\"message\":\"" + escapeJson(ex.getMessage()) + "\"}");
        } catch (IllegalArgumentException ex) {
            sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"" + escapeJson(ex.getMessage()) + "\"}");
        }
    }

    private void handleGetAllBooks(HttpExchange exchange) throws IOException {
        Book[] allBooks = library.getAllBooks();
        String jsonArray = buildBooksJsonArray(allBooks);
        String response = "{\"success\":true,\"count\":" + allBooks.length
                + ",\"capacity\":" + library.getCapacity()
                + ",\"data\":" + jsonArray + "}";
        sendJsonResponse(exchange, 200, response);
    }

    private void handleSearchBooks(HttpExchange exchange) throws IOException {
        String query = exchange.getRequestURI().getQuery();
        if (query == null || query.trim().isEmpty()) {
            sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Search query parameter (id or title) is required.\"}");
            return;
        }

        String searchId = extractQueryParam(query, "id");
        String searchTitle = extractQueryParam(query, "title");

        if (searchId != null && !searchId.trim().isEmpty()) {
            Book found = library.findById(searchId.trim());
            if (found != null) {
                Book[] result = new Book[] { found };
                sendJsonResponse(exchange, 200, "{\"success\":true,\"message\":\"Book found with ID '"
                        + escapeJson(searchId) + "'.\",\"data\":" + buildBooksJsonArray(result) + "}");
            } else {
                sendJsonResponse(exchange, 404, "{\"success\":false,\"message\":\"No book found with ID '"
                        + escapeJson(searchId) + "'.\",\"data\":[]}");
            }
            return;
        }

        if (searchTitle != null && !searchTitle.trim().isEmpty()) {
            Book[] matches = library.findByTitle(searchTitle.trim());
            if (matches.length > 0) {
                sendJsonResponse(exchange, 200, "{\"success\":true,\"message\":\"Found "
                        + matches.length + " matching book(s).\",\"data\":" + buildBooksJsonArray(matches) + "}");
            } else {
                sendJsonResponse(exchange, 404, "{\"success\":false,\"message\":\"No books found matching title '"
                        + escapeJson(searchTitle) + "'.\",\"data\":[]}");
            }
            return;
        }

        sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Please specify a valid 'id' or 'title' to search.\"}");
    }

    private void handleGetBookById(HttpExchange exchange, String bookId) throws IOException {
        if (bookId == null || bookId.trim().isEmpty()) {
            sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Book ID is required.\"}");
            return;
        }
        Book found = library.findById(bookId.trim());
        if (found != null) {
            sendJsonResponse(exchange, 200, "{\"success\":true,\"data\":" + found.toJson() + "}");
        } else {
            sendJsonResponse(exchange, 404, "{\"success\":false,\"message\":\"Book with ID '" + escapeJson(bookId) + "' not found.\"}");
        }
    }

    private void handleDeleteBook(HttpExchange exchange, String bookId) throws IOException {
        if (bookId == null || bookId.trim().isEmpty()) {
            sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Book ID is required for deletion.\"}");
            return;
        }

        try {
            library.deleteBook(bookId.trim());
            sendJsonResponse(exchange, 200, "{\"success\":true,\"message\":\"Book with ID '"
                    + escapeJson(bookId) + "' was deleted successfully.\"}");
        } catch (IllegalArgumentException ex) {
            sendJsonResponse(exchange, 404, "{\"success\":false,\"message\":\"" + escapeJson(ex.getMessage()) + "\"}");
        } catch (IllegalStateException ex) {
            sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"" + escapeJson(ex.getMessage()) + "\"}");
        }
    }

    private void handleDeleteBookByQuery(HttpExchange exchange) throws IOException {
        String query = exchange.getRequestURI().getQuery();
        String bookId = extractQueryParam(query, "id");
        if (bookId == null || bookId.trim().isEmpty()) {
            sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Book ID parameter 'id' is required for deletion.\"}");
            return;
        }
        handleDeleteBook(exchange, bookId);
    }

    // =========================================================================
    // Dashboard Summary Route
    // =========================================================================

    private void handleDashboardRoute(HttpExchange exchange, String method) throws IOException {
        if (!"GET".equals(method)) {
            sendJsonResponse(exchange, 405, "{\"success\":false,\"message\":\"Method Not Allowed\"}");
            return;
        }

        int totalTitles = library.getTotalBookTitles();
        int totalCopies = library.getTotalCopies();
        int availableCopies = library.getAvailableCopies();
        int issuedCopies = library.getIssuedCopies();
        int totalStudents = library.getStudentCount();

        String json = "{"
                + "\"success\":true,"
                + "\"totalTitles\":" + totalTitles + ","
                + "\"totalCopies\":" + totalCopies + ","
                + "\"availableCopies\":" + availableCopies + ","
                + "\"issuedCopies\":" + issuedCopies + ","
                + "\"totalStudents\":" + totalStudents
                + "}";

        sendJsonResponse(exchange, 200, json);
    }

    // =========================================================================
    // Book Issue Routes
    // =========================================================================

    private void handleIssuesRoute(HttpExchange exchange, String method, String path) throws IOException {
        if (path.equals("/api/issues") || path.equals("/api/issues/")) {
            if ("GET".equals(method)) {
                handleGetActiveIssues(exchange);
            } else if ("POST".equals(method)) {
                handleCreateIssue(exchange);
            } else {
                sendJsonResponse(exchange, 405, "{\"success\":false,\"message\":\"Method Not Allowed\"}");
            }
            return;
        }

        sendJsonResponse(exchange, 404, "{\"success\":false,\"message\":\"Issues endpoint not found\"}");
    }

    private void handleGetActiveIssues(HttpExchange exchange) throws IOException {
        IssueRecord[] activeIssues = library.getActiveIssues();
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < activeIssues.length; i++) {
            sb.append(activeIssues[i].toJson());
            if (i < activeIssues.length - 1) {
                sb.append(",");
            }
        }
        sb.append("]");

        String response = "{\"success\":true,\"count\":" + activeIssues.length + ",\"data\":" + sb.toString() + "}";
        sendJsonResponse(exchange, 200, response);
    }

    private void handleCreateIssue(HttpExchange exchange) throws IOException {
        String body = readRequestBody(exchange);
        if (body.isEmpty()) {
            sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Request body cannot be empty.\"}");
            return;
        }

        String studentId = extractJsonString(body, "studentId");
        String studentName = extractJsonString(body, "studentName");
        String bookId = extractJsonString(body, "bookId");
        String issueDate = extractJsonString(body, "issueDate");
        String expectedReturnDate = extractJsonString(body, "expectedReturnDate");

        if (studentId == null || studentId.trim().isEmpty()) {
            sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Student ID is required.\"}");
            return;
        }
        if (bookId == null || bookId.trim().isEmpty()) {
            sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Book ID is required.\"}");
            return;
        }
        if (issueDate == null || issueDate.trim().isEmpty()) {
            sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Issue date is required.\"}");
            return;
        }
        if (expectedReturnDate == null || expectedReturnDate.trim().isEmpty()) {
            sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Expected return date is required.\"}");
            return;
        }

        try {
            IssueRecord record = library.issueBook(studentId, studentName, bookId, issueDate, expectedReturnDate);
            sendJsonResponse(exchange, 201, "{\"success\":true,\"message\":\"Book '"
                    + escapeJson(record.getBook().getTitle()) + "' (ID: " + escapeJson(record.getBook().getId())
                    + ") successfully issued to " + escapeJson(record.getStudent().getName())
                    + "!\",\"data\":" + record.toJson() + "}");
        } catch (IllegalArgumentException ex) {
            sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"" + escapeJson(ex.getMessage()) + "\"}");
        } catch (IllegalStateException ex) {
            sendJsonResponse(exchange, 409, "{\"success\":false,\"message\":\"" + escapeJson(ex.getMessage()) + "\"}");
        }
    }

    // =========================================================================
    // Book Return Routes
    // =========================================================================

    private void handleReturnsRoute(HttpExchange exchange, String method, String path) throws IOException {
        if (!"POST".equals(method)) {
            sendJsonResponse(exchange, 405, "{\"success\":false,\"message\":\"Method Not Allowed\"}");
            return;
        }

        String body = readRequestBody(exchange);
        if (body.isEmpty()) {
            sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Request body cannot be empty.\"}");
            return;
        }

        String issueId = extractJsonString(body, "issueId");
        String studentId = extractJsonString(body, "studentId");
        String bookId = extractJsonString(body, "bookId");
        String returnDate = extractJsonString(body, "returnDate");

        try {
            IssueRecord returnedRecord;
            if (issueId != null && !issueId.trim().isEmpty()) {
                // Return directly by Issue ID
                returnedRecord = library.returnBookByIssueId(issueId.trim(), returnDate);
            } else if (studentId != null && bookId != null) {
                // Return by Student ID and Book ID
                returnedRecord = library.returnBook(studentId.trim(), bookId.trim(), returnDate);
            } else {
                sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Either 'issueId' or both 'studentId' and 'bookId' are required.\"}");
                return;
            }

            int overdueDays = returnedRecord.calculateOverdueDays();
            String feeNotice = "";
            if (overdueDays > 0) {
                int fee = returnedRecord.calculateLateFee(library.getLateFeePerDay());
                feeNotice = " Overdue by " + overdueDays + " day" + (overdueDays == 1 ? "" : "s")
                        + ". Late fee of ₹" + fee + " recorded.";
            }

            sendJsonResponse(exchange, 200, "{\"success\":true,\"message\":\"Book '"
                    + escapeJson(returnedRecord.getBook().getTitle()) + "' successfully returned by "
                    + escapeJson(returnedRecord.getStudent().getName()) + "!" + feeNotice + "\",\"data\":"
                    + returnedRecord.toJson(library.getLateFeePerDay()) + "}");
        } catch (IllegalArgumentException ex) {
            sendJsonResponse(exchange, 404, "{\"success\":false,\"message\":\"" + escapeJson(ex.getMessage()) + "\"}");
        } catch (IllegalStateException ex) {
            sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"" + escapeJson(ex.getMessage()) + "\"}");
        }
    }

    // =========================================================================
    // Student Routes
    // =========================================================================

    private void handleStudentsRoute(HttpExchange exchange, String method, String path) throws IOException {
        if (!"GET".equals(method)) {
            sendJsonResponse(exchange, 405, "{\"success\":false,\"message\":\"Method Not Allowed\"}");
            return;
        }

        if (path.equals("/api/students/search")) {
            String query = exchange.getRequestURI().getQuery();
            String searchQuery = extractQueryParam(query, "query");
            Student[] matched = library.searchStudents(searchQuery);
            sendJsonResponse(exchange, 200, buildStudentsJsonResponse(matched));
            return;
        }

        if (path.equals("/api/students") || path.equals("/api/students/")) {
            Student[] all = library.getAllStudents();
            sendJsonResponse(exchange, 200, buildStudentsJsonResponse(all));
            return;
        }

        sendJsonResponse(exchange, 404, "{\"success\":false,\"message\":\"Student endpoint not found\"}");
    }

    private String buildStudentsJsonResponse(Student[] studentArray) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"success\":true,\"count\":").append(studentArray.length).append(",\"data\":[");
        for (int i = 0; i < studentArray.length; i++) {
            Student s = studentArray[i];
            int activeIssues = library.getActiveIssueCountForStudent(s.getId());
            sb.append("{")
              .append("\"id\":\"").append(escapeJson(s.getId())).append("\",")
              .append("\"name\":\"").append(escapeJson(s.getName())).append("\",")
              .append("\"department\":\"").append(escapeJson(s.getDepartment())).append("\",")
              .append("\"activeIssuesCount\":").append(activeIssues)
              .append("}");
            if (i < studentArray.length - 1) {
                sb.append(",");
            }
        }
        sb.append("]}");
        return sb.toString();
    }

    // =========================================================================
    // Late Fees API Routes
    // =========================================================================

    private void handleLateFeesRoute(HttpExchange exchange, String method, String path) throws IOException {
        if (path.equals("/api/latefees") || path.equals("/api/latefees/")) {
            if ("GET".equals(method)) {
                handleGetLateFees(exchange);
            } else {
                sendJsonResponse(exchange, 405, "{\"success\":false,\"message\":\"Method Not Allowed\"}");
            }
            return;
        }

        if (path.equals("/api/latefees/pay") || path.equals("/api/latefees/pay/")) {
            if ("POST".equals(method)) {
                handlePayLateFee(exchange);
            } else {
                sendJsonResponse(exchange, 405, "{\"success\":false,\"message\":\"Method Not Allowed\"}");
            }
            return;
        }

        sendJsonResponse(exchange, 404, "{\"success\":false,\"message\":\"Late fees endpoint not found\"}");
    }

    private void handleGetLateFees(HttpExchange exchange) throws IOException {
        String query = exchange.getRequestURI().getQuery();
        String searchQuery = extractQueryParam(query, "search");
        String statusFilter = extractQueryParam(query, "status");

        IssueRecord[] records = library.getLateFeeRecords(searchQuery, statusFilter);
        int totalOverdueBooks = library.getTotalOverdueBooks();
        int totalStudentsWithPendingFines = library.getTotalStudentsWithPendingFines();
        int totalOutstandingFees = library.getTotalOutstandingLateFees();
        int totalCollectedFees = library.getTotalCollectedLateFees();
        int rate = library.getLateFeePerDay();

        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < records.length; i++) {
            sb.append(records[i].toJson(rate));
            if (i < records.length - 1) {
                sb.append(",");
            }
        }
        sb.append("]");

        String response = "{"
                + "\"success\":true,"
                + "\"count\":" + records.length + ","
                + "\"totalOverdueBooks\":" + totalOverdueBooks + ","
                + "\"totalStudentsWithPendingFines\":" + totalStudentsWithPendingFines + ","
                + "\"totalOutstandingFees\":" + totalOutstandingFees + ","
                + "\"totalCollectedFees\":" + totalCollectedFees + ","
                + "\"lateFeePerDay\":" + rate + ","
                + "\"data\":" + sb.toString()
                + "}";
        sendJsonResponse(exchange, 200, response);
    }

    private void handlePayLateFee(HttpExchange exchange) throws IOException {
        String body = readRequestBody(exchange);
        if (body.isEmpty()) {
            sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Request body cannot be empty.\"}");
            return;
        }

        String issueId = extractJsonString(body, "issueId");
        if (issueId == null || issueId.trim().isEmpty()) {
            sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Issue ID is required.\"}");
            return;
        }

        try {
            IssueRecord record = library.payLateFee(issueId.trim());
            int rate = library.getLateFeePerDay();
            sendJsonResponse(exchange, 200, "{\"success\":true,\"message\":\"Late fee of ₹"
                    + record.getLateFeePaidAmount() + " for " + escapeJson(record.getStudent().getName())
                    + " (Issue: " + escapeJson(record.getIssueId()) + ") successfully marked as Paid.\",\"data\":"
                    + record.toJson(rate) + "}");
        } catch (IllegalArgumentException ex) {
            sendJsonResponse(exchange, 404, "{\"success\":false,\"message\":\"" + escapeJson(ex.getMessage()) + "\"}");
        } catch (IllegalStateException ex) {
            sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"" + escapeJson(ex.getMessage()) + "\"}");
        }
    }

    // =========================================================================
    // Static File Serving
    // =========================================================================

    private void handleStaticFileRoute(HttpExchange exchange, String path) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod().toUpperCase())) {
            sendJsonResponse(exchange, 405, "{\"success\":false,\"message\":\"Method Not Allowed\"}");
            return;
        }

        String safePath = path.equals("/") ? "/index.html" : path;
        // Prevent directory traversal
        if (safePath.contains("..")) {
            sendJsonResponse(exchange, 403, "Forbidden");
            return;
        }

        File file = new File(frontendDir, safePath.startsWith("/") ? safePath.substring(1) : safePath);
        if (!file.exists() || file.isDirectory()) {
            sendJsonResponse(exchange, 404, "File Not Found: " + safePath);
            return;
        }

        String contentType = "text/plain";
        if (safePath.endsWith(".html")) {
            contentType = "text/html; charset=UTF-8";
        } else if (safePath.endsWith(".css")) {
            contentType = "text/css; charset=UTF-8";
        } else if (safePath.endsWith(".js")) {
            contentType = "application/javascript; charset=UTF-8";
        }

        byte[] fileBytes = readFileBytes(file);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(200, fileBytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(fileBytes);
        }
    }

    // =========================================================================
    // Helper Utilities (Zero Java Collection Classes)
    // =========================================================================

    private String buildBooksJsonArray(Book[] books) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < books.length; i++) {
            if (books[i] != null) {
                sb.append(books[i].toJson());
                if (i < books.length - 1) {
                    sb.append(",");
                }
            }
        }
        sb.append("]");
        return sb.toString();
    }

    private void sendJsonResponse(HttpExchange exchange, int statusCode, String responseJson) throws IOException {
        byte[] bytes = responseJson.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private String readRequestBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            byte[] buffer = new byte[4096];
            StringBuilder sb = new StringBuilder();
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                sb.append(new String(buffer, 0, bytesRead, StandardCharsets.UTF_8));
            }
            return sb.toString().trim();
        }
    }

    private byte[] readFileBytes(File file) throws IOException {
        byte[] data = new byte[(int) file.length()];
        try (FileInputStream fis = new FileInputStream(file)) {
            int offset = 0;
            int numRead;
            while (offset < data.length && (numRead = fis.read(data, offset, data.length - offset)) >= 0) {
                offset += numRead;
            }
        }
        return data;
    }

    private String extractQueryParam(String query, String paramName) {
        if (query == null) return null;
        String[] pairs = query.split("&");
        for (String pair : pairs) {
            String[] kv = pair.split("=", 2);
            if (kv.length >= 1 && kv[0].equalsIgnoreCase(paramName)) {
                String val = kv.length == 2 ? kv[1] : "";
                try {
                    return URLDecoder.decode(val, StandardCharsets.UTF_8.name());
                } catch (Exception e) {
                    return val;
                }
            }
        }
        return null;
    }

    private String extractJsonString(String json, String key) {
        Pattern pattern = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"([^\"]*)\"");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return unescapeJson(matcher.group(1));
        }
        return null;
    }

    private String extractJsonValue(String json, String key) {
        Pattern pattern = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"?([0-9a-zA-Z_-]+)\"?");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return null;
    }

    private String escapeJson(String input) {
        if (input == null) return "";
        return input.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
    }

    private String unescapeJson(String input) {
        if (input == null) return "";
        return input.replace("\\\"", "\"")
                    .replace("\\\\", "\\")
                    .replace("\\n", "\n")
                    .replace("\\r", "\r");
    }
}
