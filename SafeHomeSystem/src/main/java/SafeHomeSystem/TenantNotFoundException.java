// TenantNotFoundException.java
package SafeHomeSystem;

public class TenantNotFoundException extends Exception {
    public TenantNotFoundException(String name) {
        super("Tenant not found: " + name);
    }
}