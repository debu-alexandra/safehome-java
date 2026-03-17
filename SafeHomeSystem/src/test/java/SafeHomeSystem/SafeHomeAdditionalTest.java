package SafeHomeSystem;

import org.junit.Before;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class SafeHomeAdditionalTest {

    private DoorLockController ctrl;

    @Before
    public void setUp() {
        ctrl = new DoorLockController();
    }

    @Test(expected = IllegalArgumentException.class)
    public void addTenant_nullName() throws Exception {
        ctrl.addTenant("1234", null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void addTenant_blankName() throws Exception {
        ctrl.addTenant("1234", "  ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void addTenant_nullPin() throws Exception {
        ctrl.addTenant(null, "Alice");
    }

    @Test(expected = IllegalArgumentException.class)
    public void addTenant_blankPin() throws Exception {
        ctrl.addTenant("", "Alice");
    }

    @Test(expected = IllegalArgumentException.class)
    public void addTenant_pinTooShort() throws Exception {
        ctrl.addTenant("123", "Alice");
    }

    @Test(expected = IllegalArgumentException.class)
    public void removeTenant_nullName() throws Exception {
        ctrl.removeTenant(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void removeTenant_blankName() throws Exception {
        ctrl.removeTenant("  ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void enterPin_nullPin() throws Exception {
        ctrl.enterPin(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void enterPin_blankPin() throws Exception {
        ctrl.enterPin("  ");
    }

    @Test
    public void doorStartsClosed() throws Exception {
        ctrl.addTenant("1234", "Alice");
        assertEquals(DoorStatus.OPEN, ctrl.enterPin("1234"));
    }

    @Test
    public void multipleTenantsCanToggleDoor() throws Exception {
        ctrl.addTenant("1111", "Alice");
        ctrl.addTenant("2222", "Bob");

        assertEquals(DoorStatus.OPEN, ctrl.enterPin("1111"));
        assertEquals(DoorStatus.CLOSE, ctrl.enterPin("2222"));
        assertEquals(DoorStatus.OPEN, ctrl.enterPin("2222"));
    }

    @Test
    public void failedAttemptsResetAfterSuccess() throws Exception {
        ctrl.addTenant("1234", "Alice");

        for (int i = 0; i < 2; i++) {
            try { ctrl.enterPin("wrong"); } catch (InvalidPinException ignored) {}
        }

        assertEquals(DoorStatus.OPEN, ctrl.enterPin("1234"));

        try {
            ctrl.enterPin("wrong");
            fail("Expected InvalidPinException");
        } catch (InvalidPinException ignored) {}
    }

    @Test
    public void masterKeyWorksWithNoTenants() throws Exception {
        assertEquals(DoorStatus.OPEN, ctrl.enterPin(ControllerInterface.MASTER_KEY));
        assertEquals(DoorStatus.CLOSE, ctrl.enterPin(ControllerInterface.MASTER_KEY));
    }

    @Test
    public void removeAndReAddTenantWorks() throws Exception {
        ctrl.addTenant("1234", "Alice");
        ctrl.removeTenant("Alice");
        ctrl.addTenant("5678", "Alice");

        assertEquals(DoorStatus.OPEN, ctrl.enterPin("5678"));
    }

    @Test
    public void logRecordsSuccessfulEntry() throws Exception {
        ctrl.addTenant("1234", "Alice");
        ctrl.enterPin("1234");

        List<AccessLog> logs = ctrl.getAccessLogs();
        assertEquals(2, logs.size());

        AccessLog pinLog = logs.get(1);
        assertEquals("Alice", pinLog.getTenantName());
        assertEquals("enterPin", pinLog.getOperation());
        assertNull(pinLog.getErrorMessage());
        assertEquals(DoorStatus.OPEN, pinLog.getDoorStatus());
    }

    @Test
    public void logRecordsFailedEntry() throws Exception {
        ctrl.addTenant("1234", "Alice");
        try { ctrl.enterPin("0000"); } catch (InvalidPinException ignored) {}

        List<AccessLog> logs = ctrl.getAccessLogs();
        AccessLog failLog = logs.get(logs.size() - 1);

        assertEquals("Unknown", failLog.getTenantName());
        assertNotNull(failLog.getErrorMessage());
    }

    @Test
    public void logIsUnmodifiable() throws Exception {
        ctrl.addTenant("1234", "Alice");

        try {
            ctrl.getAccessLogs().add(new AccessLog("x", null, "x", DoorStatus.OPEN, null));
            fail("List should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}
    }
}