package SafeHomeSystem;

import java.util.Scanner;

public class SafeHome {

    public static void main(String[] args) {
        DoorLockController ctrl = new DoorLockController();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== SAFE HOME ACCESS SYSTEM ===");
            System.out.println("Select user type:");
            System.out.println("1. Admin");
            System.out.println("2. Tenant");
            System.out.println("3. Exit");
            System.out.print("Your choice: ");

            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                adminMenu(ctrl, scanner);
            } else if (choice.equals("2")) {
                tenantMenu(ctrl, scanner);
            } else if (choice.equals("3")) {
                System.out.println("Exiting system...");
                break;
            } else {
                System.out.println("Invalid choice. Try again.");
            }
        }
        scanner.close();
    }

    private static void adminMenu(DoorLockController ctrl, Scanner scanner) {
        System.out.println("\n--- ADMIN MENU ---");
        System.out.println("1. Add Tenant");
        System.out.println("2. Remove Tenant");
        System.out.println("3. View Access Logs");
        System.out.print("Your choice: ");

        String choice = scanner.nextLine();

        try {
            if (choice.equals("1")) {
                System.out.print("Enter new tenant name: ");
                String name = scanner.nextLine();
                System.out.print("Enter pin for tenant: ");
                String pin = scanner.nextLine();
                ctrl.addTenant(pin, name);
                System.out.println("Tenant added successfully!");

            } else if (choice.equals("2")) {
                System.out.print("Enter tenant name to remove: ");
                String name = scanner.nextLine();
                ctrl.removeTenant(name);
                System.out.println("Tenant removed successfully!");

            } else if (choice.equals("3")) {
                System.out.println("\n--- ACCESS LOGS ---");
                for (AccessLog log : ctrl.getAccessLogs()) {
                    System.out.println(log.getDateTime() + " | " + log.getTenantName() + " | "
                            + log.getOperation() + " | Door: " + log.getDoorStatus()
                            + (log.getErrorMessage() != null ? " | Err: " + log.getErrorMessage() : ""));
                }
            } else {
                System.out.println("Invalid choice.");
            }
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    private static void tenantMenu(DoorLockController ctrl, Scanner scanner) {
        System.out.println("\n--- TENANT MENU ---");
        System.out.print("Enter PIN to access door: ");
        String pin = scanner.nextLine();

        try {
            DoorStatus status = ctrl.enterPin(pin);
            System.out.println("SUCCESS! Door is now: " + status);
        } catch (Exception e) {
            System.out.println("ACCESS DENIED: " + e.getMessage());
            if (e instanceof TooManyAttemptsException) {
                System.out.println("SYSTEM LOCKED! Please contact Admin for Master Key.");
            }
        }
    }
}