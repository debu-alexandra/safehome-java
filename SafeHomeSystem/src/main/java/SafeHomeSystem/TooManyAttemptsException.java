// TooManyAttemptsException.java
package SafeHomeSystem;

public class TooManyAttemptsException extends Exception {
    public TooManyAttemptsException() {
        super("Too many failed attempts — use master key to reset");
    }
}