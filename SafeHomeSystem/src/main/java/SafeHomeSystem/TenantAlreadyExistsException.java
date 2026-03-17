// TenantAlreadyExistsException.java
package SafeHomeSystem;

public class TenantAlreadyExistsException extends Exception {
    public TenantAlreadyExistsException(String name) {
        super("Tenant already exists: " + name);
    }
}