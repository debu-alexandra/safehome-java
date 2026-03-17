package SafeHomeSystem;

public class InvalidPinException extends Exception {
    public InvalidPinException() {
        super("Invalid Pin");
    }
}
