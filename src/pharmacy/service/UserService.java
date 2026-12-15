package pharmacy.service;

import java.util.ArrayList;
import java.util.List;

import pharmacy.model.Admin;
import pharmacy.model.Employee;
import pharmacy.model.Pharmacist;
import pharmacy.model.User;
import pharmacy.storage.DataFileException;
import pharmacy.storage.FileManager;
import pharmacy.util.Validator;

/**
 * admin user management: add, update, delete, list, find and search users.
 *
 * Fileformat : role|id|name|phone|username|password (the norm for all)
 *
 * The users are loaded into a list (as objects) when the service is created,
 * and the whole list is saved back after every add / update / delete (using write from the fileManager that i wrote yayyyyy).
 *
 * Problems are thrown back with IllegalArgumentException and a message gets
 * showen to the user. A failed save throws DataFileException and the change is undone (because of temp files usage).
 */

public class UserService {
    private static final String USERS_FILE = "users.txt";

    private final AuthService authService;   // permission checks are added in round 3 (R3-T6)
    private final FileManager fileManager = new FileManager();
    private final List<User> users = new ArrayList<>();

    public UserService(AuthService authService) {
        this.authService = authService;
        load();
    }


    /** creates the right user subclass for a role name (used by the GUI pronounced as goo-ey role dropdown list). */
    public static User createUser(String role, int id, String name, String phone, String username, String password) {
        if (role == null) {
            throw new IllegalArgumentException("Role is required.");
        }
        switch (role) {
            case "Admin":
                return new Admin(id, name, phone, username, password);
            case "Pharmacist":
                return new Pharmacist(id, name, phone, username, password);
            case "Employee":
                return new Employee(id, name, phone, username, password);
            default:
                throw new IllegalArgumentException("Unknown role: " + role);
        }
    }

    /** adds a new user. The id is set here (highest id + 1 always incremental non-repeating the easy lazy way). */
    public void add(User user) {
        authService.requirePermission(User.MANAGE_USERS);
        if (user == null) {
            throw new IllegalArgumentException("User is required.");
        }
        String name = clean(user.getName());
        String phone = clean(user.getPhone());
        String username = clean(user.getUsername());
        String password = user.getPassword() == null ? "" : user.getPassword();

        checkFields(name, phone, username, password);
        checkUsernameFree(username, -1); //written later as a helper checks if username already exists

        User saved = createUser(user.getRole(), nextId(), name, phone, username, password);

        List<User> backup = new ArrayList<>(users); //save a backup of users
        users.add(saved);
        saveOrRollback(backup);
    }

    /**
     * updates the user with this id. A blank password keeps the old one so no null passwords may exist (i am such a good coder ngl).
     * the username must stay unique (checkUsernameFree), and the last admin cannot be changed to another role (atleast 1 admin should exist at all times or we can't manage the system from GUI atleast).
     */
    public void update(int id, String name, String phone, String username,
                       String password, String role) {
        authService.requirePermission(User.MANAGE_USERS);
        User old = findById(id);
        if (old == null) {
            throw new IllegalArgumentException("User not found.");
        }

        name = clean(name);
        phone = clean(phone);
        username = clean(username);
        boolean keepPassword = password == null || password.isEmpty();
        String newPassword = keepPassword ? old.getPassword() : password;

        checkFields(name, phone, username, newPassword);
        checkUsernameFree(username, id);

        if (old.getRole().equals("Admin") && !"Admin".equals(role) && countAdmins() == 1) {
            throw new IllegalArgumentException("Cannot change the role of the last Admin.");
        }

        // A new object is built (instead of editing the old one) so the change can be undone later (Rollback).
        User updated = createUser(role, id, name, phone, username, newPassword);

        List<User> backup = new ArrayList<>(users);
        users.set(users.indexOf(old), updated);
        saveOrRollback(backup);
        // if the admin edited their own account, the current session must use the new role/details
        authService.refreshCurrentUser(updated);
    }

    /** Deletes a user. Refuses to delete the logged-in user or the last admin (deleting the logged-in user may create runtime and saved data mismatch which is nasty and i already discussed deleting all admins above). */
    public void delete(int id, User currentUser) {
        authService.requirePermission(User.MANAGE_USERS);
        User target = findById(id);
        if (target == null) {
            throw new IllegalArgumentException("User not found.");
        }
        if (currentUser != null && currentUser.getId() == id) {
            throw new IllegalArgumentException("You cannot delete the account you are logged in with.");
        }
        if (target.getRole().equals("Admin") && countAdmins() == 1) {
            throw new IllegalArgumentException("Cannot delete the last Admin.");
        }

        List<User> backup = new ArrayList<>(users);
        users.remove(target);
        saveOrRollback(backup);
    }

    /** Returns a copy of the list of all users yup just that it is two lines what did ya expect. */
    public List<User> list() {
        authService.requirePermission(User.MANAGE_USERS);
        return new ArrayList<>(users);
    }

    /** returns the user with this id, or null if there is none matching it. */
    public User findById(int id) {
        authService.requirePermission(User.MANAGE_USERS);
        for (User u : users) {
            if (u.getId() == id) {
                return u;
            }
        }
        return null;
    }

    /** partial, case-insensitive search on name or username. An empty keyword returns everyone. */
    public List<User> search(String keyword) {
        authService.requirePermission(User.MANAGE_USERS);
        String k = keyword == null ? "" : keyword.trim().toLowerCase(); //this is weird i know but let me explain and it will take a minute so bear with me here
        //what this does is it sets "k" to the given parameter then sees if k == null or not if it doesn't then it calls trim() which removes spaces then makes it all toLowerCase hope you understood it is a mess but a beautiful creation of mine

        if (k.isEmpty()) {
            return list(); //if null (empty) then return all results there is
        }

        List<User> result = new ArrayList<>();

        for (User u : users) { //loops through the users in our system and checks if they contain "k" if k="zi" || k="ya" for example then returning "Ziyad" is valid because it is case-insensitive and both "ya" and "zi" work because it checks if it contains not if exact match
            if (u.getName().toLowerCase().contains(k) || u.getUsername().toLowerCase().contains(k)) {
                result.add(u);
            }
        }
        return result;
    }

    // some helpers most are self explanatory you can skip or read them

    private void load() {
        users.clear();
        for (String[] row : fileManager.read(USERS_FILE)) {
            User u = fromRow(row);
            if (u != null) {
                users.add(u);
            }
        }
    }

    /** turns a file row into a user, or null if the row is corrupted or the role is unknown (basically disgards data if not correct). */
    private User fromRow(String[] row) {
        if (row.length < 6) {
            return null;
        }
        try {
            return createUser(row[0], Integer.parseInt(row[1].trim()),
                    row[2], row[3], row[4], row[5]);
        } catch (IllegalArgumentException e) {   // bad id or unknown role then throw error
            return null;
        }
    }

    //toRow to turn all data into ready to save structure
    private String[] toRow(User u) {
        return new String[] {u.getRole(), String.valueOf(u.getId()), u.getName(),
                u.getPhone(), u.getUsername(), u.getPassword()};
    }

    private void save() {
        List<String[]> rows = new ArrayList<>();
        for (User u : users) {
            rows.add(toRow(u));
        }
        fileManager.write(USERS_FILE, rows);
    }

    /** Saves the list of users and if saving fails puts the old list back so memory matches the file. */
    private void saveOrRollback(List<User> backup) {
        try {
            save();
        } catch (DataFileException e) {
            users.clear();
            users.addAll(backup);
            throw e;
        }
    }

    private int nextId() {
        int max = 0;
        for (User u : users) { //i could've done this better than looping through all users hmmmm maybe but i am lazy and can't think of a better way
            max = Math.max(max, u.getId());
        }
        return max + 1;
    }

    private int countAdmins() {
        int count = 0;
        for (User u : users) {
            if (u.getRole().equals("Admin")) {
                count++;
            }
        }
        return count;
    }

    /** username must not be used by another user tldr must be special (oh and case-insensitive). */
    private void checkUsernameFree(String username, int ignoreId) {
        for (User u : users) {
            if (u.getId() != ignoreId && u.getUsername().equalsIgnoreCase(username)) {
                throw new IllegalArgumentException("This username is already taken.");
            }
        }
    }

    private void checkFields(String name, String phone, String username, String password) {
        Validator.requireText("Name", name); //you will find the validator code in util if you wanna read it, it is small
        Validator.requireText("Username", username);
        Validator.requireText("Password", password);
        Validator.requireText("Phone", phone);
    }

    private String clean(String value) {
        return value == null ? "" : value.trim(); //remove white spaces just that
    }
}
