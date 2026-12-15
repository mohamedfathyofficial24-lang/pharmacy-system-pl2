package pharmacy.service;

import pharmacy.model.Medicine;
import pharmacy.model.User;
import pharmacy.storage.DataFileException;
import pharmacy.storage.FileManager;

import java.util.ArrayList;
import java.util.List;

// This class reads and edits the medicines in "medicines.txt"
public class MedicineService {

    private static final String FILE_NAME = "medicines.txt";

    private FileManager fileManager;
    private AuthService authService; // may be null (then no permission check, used by tests only)
    private List<Medicine> medicines;

    // Constructor: load all medicines from the file when the service is created
    public MedicineService() {
        fileManager = new FileManager();
        medicines = new ArrayList<>();
        loadFromFile();
    }

    // Same, but add / update / delete are checked against the logged-in user (R3-T6)
    public MedicineService(AuthService authService) {
        this();
        this.authService = authService;
    }

    // Reloads the list from the file. Needed after SalesService changes the stock directly in the file.
    public void reload() {
        loadFromFile();
    }

    private void require(String permission) {
        if (authService != null) {
            authService.requirePermission(permission);
        }
    }

    // ---------------- add ----------------
    public void add(Medicine medicine) {
        require(User.MANAGE_MEDICINES);
        if (medicine == null) {
            throw new IllegalArgumentException("Medicine cannot be null");
        }
        if (medicine.getCode() == null || medicine.getCode().isBlank()) {
            throw new IllegalArgumentException("Medicine code cannot be null or blank");
        }
        if (medicine.getName() == null || medicine.getName().isBlank()) {
            throw new IllegalArgumentException("Medicine name cannot be null or blank");
        }
        // findByCode ignores capital/small letters
        if (findByCode(medicine.getCode()) != null) {
            throw new IllegalArgumentException("Medicine code already exists: " + medicine.getCode());
        }
        medicines.add(medicine);
        try {
            saveToFile();
        } catch (DataFileException e) {
            medicines.remove(medicine);   // keep memory matching the file
            throw e;
        }
    }

    // ---------------- update ----------------
    // We find the medicine by its code, then change everything EXCEPT the code
    public void update(Medicine updated) {
        require(User.MANAGE_MEDICINES);
        if (updated == null) {
            throw new IllegalArgumentException("Medicine cannot be null");
        }
        Medicine old = findByCode(updated.getCode());
        if (old == null) {
            throw new IllegalArgumentException("Medicine not found: " + updated.getCode());
        }
        // snapshot so the object can be restored if saving fails
        String oldName = old.getName();
        double oldPrice = old.getPrice();
        String oldCategory = old.getCategory();
        int oldQuantity = old.getQuantity();
        java.time.LocalDate oldExpiry = old.getExpiryDate();

        old.setName(updated.getName());
        old.setPrice(updated.getPrice());
        old.setCategory(updated.getCategory());
        old.setQuantity(updated.getQuantity());
        old.setExpiryDate(updated.getExpiryDate());
        try {
            saveToFile();
        } catch (DataFileException e) {
            old.setName(oldName);
            old.setPrice(oldPrice);
            old.setCategory(oldCategory);
            old.setQuantity(oldQuantity);
            old.setExpiryDate(oldExpiry);
            throw e;
        }
    }

    // ---------------- delete ----------------
    public void delete(String code) {
        require(User.MANAGE_MEDICINES);
        Medicine medicine = findByCode(code);
        if (medicine == null) {
            throw new IllegalArgumentException("Medicine not found: " + code);
        }
        int index = medicines.indexOf(medicine);
        medicines.remove(medicine);
        try {
            saveToFile();
        } catch (DataFileException e) {
            medicines.add(index, medicine);
            throw e;
        }
    }

    // ---------------- list ----------------
    // Returns a COPY of the list sorted by name
    public List<Medicine> list() {
        List<Medicine> copy = new ArrayList<>(medicines);
        copy.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        return copy;
    }

    // ---------------- findByCode ----------------
    // Returns the medicine, or null if not found
    public Medicine findByCode(String code) {
        if (code == null) {
            return null;
        }
        for (Medicine m : medicines) {
            if (m.getCode().equalsIgnoreCase(code.trim())) {
                return m;
            }
        }
        return null;
    }

    // ---------------- searchByName ----------------
    // Partial + case-insensitive: "pan" finds "Panadol"
    public List<Medicine> searchByName(String keyword) {
        List<Medicine> result = new ArrayList<>();
        if (keyword == null) {
            return result;
        }
        String key = keyword.trim().toLowerCase();
        for (Medicine m : medicines) {
            if (m.getName().toLowerCase().contains(key)) {
                result.add(m);
            }
        }
        return result;
    }

    // ---------------- search ----------------
    // Searches in the name OR the code
    public List<Medicine> search(String keyword) {
        List<Medicine> result = new ArrayList<>();
        if (keyword == null) {
            return result;
        }
        String key = keyword.trim().toLowerCase();
        for (Medicine m : medicines) {
            if (m.getName().toLowerCase().contains(key)
                    || m.getCode().toLowerCase().contains(key)) {
                result.add(m);
            }
        }
        return result;
    }

    // ---------------- reduceStock ----------------
    public void reduceStock(String code, int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }
        Medicine medicine = findByCode(code);
        if (medicine == null) {
            throw new IllegalArgumentException("Medicine not found: " + code);
        }
        if (qty > medicine.getQuantity()) {
            throw new IllegalArgumentException("Not enough stock. Available: " + medicine.getQuantity());
        }
        int oldQty = medicine.getQuantity();
        medicine.setQuantity(oldQty - qty);
        try {
            saveToFile();
        } catch (DataFileException e) {
            medicine.setQuantity(oldQty);
            throw e;
        }
    }

    // ---------------- increaseStock ----------------
    public void increaseStock(String code, int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }
        Medicine medicine = findByCode(code);
        if (medicine == null) {
            throw new IllegalArgumentException("Medicine not found: " + code);
        }
        int oldQty = medicine.getQuantity();
        medicine.setQuantity(oldQty + qty);
        try {
            saveToFile();
        } catch (DataFileException e) {
            medicine.setQuantity(oldQty);
            throw e;
        }
    }

    // ================ file helpers ================

    // Read every row from the file and turn it into a Medicine object
    private void loadFromFile() {
        medicines.clear();
        List<String[]> rows = fileManager.read(FILE_NAME);
        for (String[] row : rows) {
            medicines.add(Medicine.fromRow(row));
        }
    }

    // Write all medicines back to the file
    private void saveToFile() {
        List<String[]> rows = new ArrayList<>();
        for (Medicine m : medicines) {
            rows.add(new String[] {
                m.getCode(),
                m.getName(),
                String.valueOf(m.getPrice()),
                m.getCategory(),
                String.valueOf(m.getQuantity()),
                String.valueOf(m.getExpiryDate())
            });
        }
        fileManager.write(FILE_NAME, rows);
    }
}
