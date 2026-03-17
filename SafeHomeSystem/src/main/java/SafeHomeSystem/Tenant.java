package SafeHomeSystem;

import java.util.Objects;

public class Tenant {

    private final String name;

    public Tenant(String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Tenant name must not be null or blank");
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Tenant tenant = (Tenant) o;
        return Objects.equals(name, tenant.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public String toString() {
        return "Tenant{name='" + name + "'}";
    }
}