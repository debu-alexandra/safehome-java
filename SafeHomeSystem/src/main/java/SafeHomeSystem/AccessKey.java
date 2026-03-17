package SafeHomeSystem;

public class AccessKey {

    private final String pin;

    public AccessKey(String pin) {
        if (pin == null || pin.isBlank())
            throw new IllegalArgumentException("PIN must not be null or blank");
        this.pin = pin;
    }

    public String getPin() {
        return pin;
    }
}