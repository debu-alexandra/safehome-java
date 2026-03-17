package SafeHomeSystem;

public interface ControllerInterface {

    String MASTER_KEY = "MasterKeyValue";
    String MASTER_TENANT_NAME = "MasterTenant";

    /**
     * Toggles the door after validating the PIN.
     * Master key resets the failed-attempt counter and toggles unconditionally.
     * After 3 consecutive failures the system locks out until master key is used.
     */
    DoorStatus enterPin(String pin) throws Exception;

    /** @throws TenantAlreadyExistsException if name is already registered */
    void addTenant(String pin, String name) throws Exception;

    /** @throws TenantNotFoundException if name is not registered */
    void removeTenant(String name) throws Exception;
}