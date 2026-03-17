package SafeHomeSystem;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DoorLockController implements ControllerInterface {

    private static final int MIN_PIN_LENGTH = 4;
    private static final int MAX_FAILED_ATTEMPTS = 3;

    private final Map<Tenant, AccessKey> validAccess = new HashMap<>();
    private final List<AccessLog> accessLogs = new ArrayList<>();
    private final Door door = new Door();
    private int failedAttempts = 0;

    @Override
    public DoorStatus enterPin(String pin) throws Exception {
        validateNotBlank(pin, "PIN");

        if (pin.equals(MASTER_KEY)) {
            failedAttempts = 0;
            toggleDoor();
            log(MASTER_TENANT_NAME, "enterPin", null);
            return door.getStatus();
        }

        if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
            throw new TooManyAttemptsException();
        }

        Tenant matched = findTenantByPin(pin);

        if (matched != null) {
            failedAttempts = 0;
            toggleDoor();
            log(matched.getName(), "enterPin", null);
            return door.getStatus();
        }

        failedAttempts++;
        log("Unknown", "enterPin", "Invalid pin");

        if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
            throw new TooManyAttemptsException();
        }

        throw new InvalidPinException();
    }

    @Override
    public void addTenant(String pin, String name) throws Exception {
        validateNotBlank(name, "Tenant name");
        validatePin(pin);

        Tenant tenant = new Tenant(name);
        if (validAccess.containsKey(tenant)) {
            throw new TenantAlreadyExistsException(name);
        }

        validAccess.put(tenant, new AccessKey(pin));
        log(name, "addTenant", null);
    }

    @Override
    public void removeTenant(String name) throws Exception {
        validateNotBlank(name, "Tenant name");

        Tenant tenant = new Tenant(name);
        if (!validAccess.containsKey(tenant)) {
            throw new TenantNotFoundException(name);
        }

        validAccess.remove(tenant);
        log(name, "removeTenant", null);
    }

    public List<AccessLog> getAccessLogs() {
        return Collections.unmodifiableList(accessLogs);
    }

    private void toggleDoor() {
        if (door.getStatus() == DoorStatus.OPEN) {
            door.lockDoor();
        } else {
            door.unlockDoor();
        }
    }

    private Tenant findTenantByPin(String pin) {
        for (Map.Entry<Tenant, AccessKey> entry : validAccess.entrySet()) {
            if (entry.getValue().getPin().equals(pin)) {
                return entry.getKey();
            }
        }
        return null;
    }

    private void log(String tenantName, String operation, String errorMessage) {
        accessLogs.add(new AccessLog(
                tenantName,
                LocalDateTime.now(),
                operation,
                door.getStatus(),
                errorMessage
        ));
    }

    private void validateNotBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be null or blank");
        }
    }

    private void validatePin(String pin) {
        validateNotBlank(pin, "PIN");
        if (pin.length() < MIN_PIN_LENGTH) {
            throw new IllegalArgumentException("PIN must be at least " + MIN_PIN_LENGTH + " characters");
        }
    }
}