package pharmacy.service;

// MERGE NOTE: took the version from main as-is (our branch only had "// TODO").

import pharmacy.model.Admin;
import pharmacy.model.Employee;
import pharmacy.model.Pharmacist;
import pharmacy.model.User;
import pharmacy.storage.FileManager;

public class AuthService {
    private static final String USERS_FILE = "users.txt";
    private final FileManager fileManager = new FileManager();
    private User currentUser;

    public User login(String username, String password) {
        currentUser = null;
        var rows = fileManager.read(USERS_FILE); // read on every login

        if (rows.isEmpty()) { // If empty, create admin row.
            String[] admin = {"Admin", "1", "Default Admin", "", "admin", "admin123"};
            fileManager.append(USERS_FILE, admin);
            rows.add(admin);
        }

        for (String[] row : rows) {
            if (row.length >= 6 && row[4].equals(username) && row[5].equals(password)) {
                User candidate = this.toUser(row); // function to turn the array into a user _ is below.
                if (candidate != null) {
                    currentUser = candidate;
                }
                break;
            }
        }
        return currentUser;
    }

    private User toUser(String[] row) {
        try {
            if (row[0].equals("Admin")) {
                return new Admin(Integer.parseInt(row[1].trim()), row[2], row[3], row[4], row[5]);
            } else if (row[0].equals("Pharmacist")) {
                return new Pharmacist(Integer.parseInt(row[1].trim()), row[2], row[3], row[4], row[5]); // ID from "1" to 1. Other Objects remain the same.
            } else if (row[0].equals("Employee")) {
                return new Employee(Integer.parseInt(row[1].trim()), row[2], row[3], row[4], row[5]);
            }
        } catch (NumberFormatException e) {
            return null; // malformed row is ignored instead of crashing login
        }
        return null; // If user type == null, then type not recognized.
    }

    public User getCurrentUser() { return currentUser; }
    // Keeps the logged-in session in sync when the current user's own account is updated.
    void refreshCurrentUser(User updated) {
        if (currentUser != null && updated != null && currentUser.getId() == updated.getId()) {
            currentUser = updated;
        }
    }
    public void logout() { currentUser = null; }
    public boolean isLoggedIn() { return currentUser != null; }

    public boolean hasPermission(String permission) {
        return isLoggedIn() && currentUser.hasPermission(permission);
    }

    // Enforces a permission inside the services (hiding a tab is not enough).
    // Throws SecurityException if nobody is logged in or the user lacks the permission.
    public void requirePermission(String permission) {
        if (!isLoggedIn()) {
            throw new SecurityException("You must log in first.");
        }
        if (!currentUser.hasPermission(permission)) {
            throw new SecurityException("You are not allowed to do this.");
        }
    }
}
