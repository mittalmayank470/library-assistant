/**
 * Base class representing a Person in the library system.
 * Demonstrates:
 * 1. Encapsulation: Private fields with constructor initialization and getters.
 * 2. Inheritance: Serves as the superclass for specific roles such as Student.
 * 3. Abstraction & Polymorphism: Declares the abstract method getRoleDescription()
 *    which must be implemented by subclasses.
 */
public abstract class Person {

    // Private fields - Encapsulation
    private String id;
    private String name;

    /**
     * Constructor for Person superclass.
     *
     * @param id   Unique identifier of the person.
     * @param name Full name of the person.
     * @throws IllegalArgumentException if id or name is invalid.
     */
    public Person(String id, String name) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Person ID cannot be empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Person name cannot be empty.");
        }
        this.id = id.trim();
        this.name = name.trim();
    }

    // Getters for controlled read access
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /**
     * Abstract method defining the role description contract.
     * Subclasses provide their specific implementation, demonstrating
     * runtime polymorphism.
     *
     * @return Role description string.
     */
    public abstract String getRoleDescription();

    @Override
    public String toString() {
        return "Person[ID=" + id + ", Name=" + name + "]";
    }
}
