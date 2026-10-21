/**
 * Interface representing a borrowable item in the library.
 * Demonstrates Abstraction by declaring a contract for availability
 * and checkout operations without exposing internal implementation details.
 */
public interface Borrowable {

    /**
     * Checks if at least one copy of the item is available for borrowing.
     *
     * @return true if available quantity is greater than 0, false otherwise.
     */
    boolean isAvailable();

    /**
     * Attempts to borrow a copy of the item.
     *
     * @return true if borrowing was successful, false if no copies are available.
     */
    boolean borrowItem();

    /**
     * Attempts to return a borrowed copy of the item.
     *
     * @return true if return was successful, false if all copies are already returned.
     */
    boolean returnItem();
}
