/**
 * Represents a Student in the library system.
 * Demonstrates:
 * 1. Inheritance: Extends Person and calls super(id, name) to reuse base attributes.
 * 2. Polymorphism: Overrides getRoleDescription() to provide student-specific behavior.
 * 3. Encapsulation: Maintains private field department with getter.
 */
public class Student extends Person {

    // Subclass-specific field
    private String department;

    /**
     * Constructor demonstrating the super() call to initialize superclass fields.
     *
     * @param id         Student identification number.
     * @param name       Student full name.
     * @param department Academic department (e.g. "Computer Science").
     */
    public Student(String id, String name, String department) {
        // Call to superclass constructor - Inheritance in action
        super(id, name);

        if (department == null || department.trim().isEmpty()) {
            throw new IllegalArgumentException("Department cannot be empty.");
        }
        this.department = department.trim();
    }

    /**
     * Overloaded constructor defaulting department to "General".
     *
     * @param id   Student identification number.
     * @param name Student full name.
     */
    public Student(String id, String name) {
        this(id, name, "General");
    }

    public String getDepartment() {
        return department;
    }

    /**
     * Overridden method demonstrating Runtime Polymorphism.
     * When invoked via a Person reference, Java's dynamic method dispatch
     * executes this implementation at runtime.
     *
     * @return Specific role description for a student member.
     */
    @Override
    public String getRoleDescription() {
        return "Student Member [ID: " + getId() + ", Name: " + getName()
                + ", Department: " + department + "] - Eligible to borrow library books.";
    }

    /**
     * Formats this Student object as a JSON string.
     *
     * @return JSON representation of the student.
     */
    public String toJson() {
        return "{"
                + "\"id\":\"" + escapeJson(getId()) + "\","
                + "\"name\":\"" + escapeJson(getName()) + "\","
                + "\"department\":\"" + escapeJson(department) + "\""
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
        return "Student[ID=" + getId() + ", Name=" + getName() + ", Dept=" + department + "]";
    }
}
