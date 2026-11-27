/*
package pharmacy.service;
import java.io.*;
public class AuthService {
    public boolean authenticate(String usernameEntry, String passwordEntry){
        try (BufferedReader reader = new BufferedReader(new FileReader("users.txt"))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] parts = line.split(",", 2);

                String name = parts[0];
                String password = parts[1];

                if((name.equals(usernameEntry)) && (password.equals(passwordEntry))){
                    return true;
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }
}
*/

package pharmacy.service;

import pharmacy.model.Admin;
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
                currentUser = this.toUser(row); // function to turn the array into a user _ is below.
                break;
            }
        }
        return currentUser;
    }

    private User toUser(String[] row) {
        if (row[0].equals("Admin")) {
            return new Admin(Integer.parseInt(row[1]), row[2], row[3], row[4], row[5]);
        } else if (row[0].equals("Pharmacist")) {
            return new Pharmacist(Integer.parseInt(row[1]), row[2], row[3], row[4], row[5]); // ID from "1" to 1. Other Objects remain the same.
        }
        return null; // If user type == null, then type not recognized.
    }

    public User getCurrentUser() { return currentUser; }
    public void logout() { currentUser = null; }
    public boolean isLoggedIn() { return currentUser != null; }

    public boolean hasPermission(String permission) {
        return isLoggedIn() && currentUser.hasPermission(permission);
    }
}