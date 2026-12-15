package pharmacy.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import pharmacy.model.Medicine;
import pharmacy.model.Restock;
import pharmacy.model.Supplier;
import pharmacy.model.User;
import pharmacy.storage.FileManager;

public class InventoryService {
    //Constants
    public static final int NEAR_EXPIRY_DAYS = 30;
    public static final int LOW_STOCK_THRESHOLD = 10;

    private static final String FILE_NAME = "restocks.txt";

    private final AuthService authService;
    private final MedicineService medicineService;
    private final SupplierService supplierService;
    private final FileManager fileManager = new FileManager();


    //Constructor
    public InventoryService(AuthService authService, MedicineService medicineService, SupplierService supplierService) {
        this.authService = authService;
        this.medicineService = medicineService;
        this.supplierService = supplierService;
    }
    // checks if the medicine exists, if the supplier exists, if the supplier supplies the medicine, and if the quantity is greater than zero
    public void restock(String medicinecode, int supplierId, int qty){
        authService.requirePermission(User.MANAGE_INVENTORY);
        Medicine medicine = medicineService.findByCode(medicinecode);
        if (medicine == null) {
            throw new IllegalArgumentException("Medicine not found: " + medicinecode);
        }
        Supplier supplier = supplierService.findById(supplierId);
        if (supplier == null) {
            throw new IllegalArgumentException("Supplier not found: " + supplierId);
        }
        if(!supplier.supplies(medicinecode)){
            throw new IllegalArgumentException("Supplier " + supplier.getName() + " does not supply medicine " + medicinecode);
        }
        if (qty <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }

        int oldQty = medicine.getQuantity(); // in case there was an error, we can revert the quantity back to the old value

        medicineService.increaseStock(medicinecode, qty);

        // Create a new Restock object with the current date to append to the restocks.txt file. If there is an error, revert the stock back to the old value and throw an exception.
        Restock restock = new Restock(medicinecode, supplierId, qty, LocalDate.now());

        try {
            fileManager.append(FILE_NAME, new String[] {
                restock.getMedicineCode(),
                restock.getSupplierId() + "",
                String.valueOf(restock.getQuantity()),
                restock.getDate().toString()
            });
        } catch (Exception e) {
            // undo through reduceStock: update() needs MANAGE_MEDICINES, which an Employee does not have
            medicineService.reduceStock(medicinecode, qty);
            throw new RuntimeException("Failed to save restock record. Stock has been reverted.", e);
        }

    }
    // Retrieves the restock history, with the most recent restocks first.
    public List<Restock> getRestockHistory() {
        List<Restock> history = loadAllRestocksFromFile();
        Collections.reverse(history);
        return history;
    }
    // Retrieves the restock history for a specific medicine code, with the most recent restocks first.
    public List<Restock> getRestockHistory(String code) {
        List<Restock> filtered = new ArrayList<>();
        // if the code is null or blank, return an empty list
        if (code == null || code.isBlank()) {
            return filtered;
        }
        for (Restock r : getRestockHistory()) {
            if (r.getMedicineCode().equalsIgnoreCase(code.trim())) {
                filtered.add(r);
            }
        }
        return filtered;
    }

    // Retrieves the restock history, with the most recent restocks first.
    private List<Restock> loadAllRestocksFromFile() {
        List<Restock> list = new ArrayList<>();
        List<String[]> rows = fileManager.read(FILE_NAME);
        for (String[] row : rows) {
            if (row.length < 4) {
                continue;
            }
            String medCode = row[0];
            int supId = Integer.parseInt(row[1]);
            int qty = Integer.parseInt(row[2]);
            LocalDate date = LocalDate.parse(row[3]);
            list.add(new Restock(medCode, supId, qty, date));
        }
        return list;
    }

    // Returns all medicines whose expiry date is before today (oldest first)
    public List<Medicine> getExpired() {
        return getExpired(LocalDate.now());
    }

    // Overload that accepts 'today' so tests do not depend on the real system date
    public List<Medicine> getExpired(LocalDate today) {
        if (today == null) {
            throw new IllegalArgumentException("Date cannot be null.");
        }

        List<Medicine> expiredList = new ArrayList<>();
        List<Medicine> allMedicines = medicineService.list();

        for (Medicine m : allMedicines) {
            LocalDate expiry = m.getExpiryDate();
            // Strictly before today (medicines expiring today are NOT expired)
            if (expiry != null && expiry.isBefore(today)) {
                expiredList.add(m);
            }
        }

        sortByExpiryDate(expiredList);
        return expiredList;
    }

    // Returns medicines expiring within the default 30 days (soonest first)
    public List<Medicine> getNearExpiry() {
        return getNearExpiry(NEAR_EXPIRY_DAYS, LocalDate.now());
    }

    // Returns medicines that are not expired yet and will expire within 'days' (soonest first)
    public List<Medicine> getNearExpiry(int days) {
        return getNearExpiry(days, LocalDate.now());
    }

    // Overload that accepts 'today' so tests do not depend on the real system date
    public List<Medicine> getNearExpiry(int days, LocalDate today) {
        if (today == null) {
            throw new IllegalArgumentException("Date cannot be null.");
        }
        if (days < 0) {
            throw new IllegalArgumentException("Days cannot be negative.");
        }

        LocalDate limitDate = today.plusDays(days);
        List<Medicine> nearExpiryList = new ArrayList<>();
        List<Medicine> allMedicines = medicineService.list();

        for (Medicine m : allMedicines) {
            LocalDate expiry = m.getExpiryDate();
            // Today or after today, and on or before (today + days)
            if (expiry != null && !expiry.isBefore(today) && !expiry.isAfter(limitDate)) {
                nearExpiryList.add(m);
            }
        }

        sortByExpiryDate(nearExpiryList);
        return nearExpiryList;
    }

    // ---------------- Low Stock ----------------

    // Returns medicines with quantity less than the default threshold (10), lowest first
    public List<Medicine> getLowStock() {
        return getLowStock(LOW_STOCK_THRESHOLD);
    }

    // Returns medicines with quantity less than 'threshold' (lowest quantity first)
    public List<Medicine> getLowStock(int threshold) {
        if (threshold < 0) {
            throw new IllegalArgumentException("Threshold cannot be negative.");
        }

        List<Medicine> lowStockList = new ArrayList<>();
        List<Medicine> allMedicines = medicineService.list();

        for (Medicine m : allMedicines) {
            if (m.getQuantity() < threshold) {
                lowStockList.add(m);
            }
        }

        sortByQuantity(lowStockList);
        return lowStockList;
    }

    // ---------------- Sorting Helpers ----------------

    // Sorts medicines in ascending order by expiry date (oldest / soonest first)
    private void sortByExpiryDate(List<Medicine> list) {
        for (int i = 0; i < list.size() - 1; i++) {
            for (int j = i + 1; j < list.size(); j++) {
                if (list.get(j).getExpiryDate().isBefore(list.get(i).getExpiryDate())) {
                    Medicine temp = list.get(i);
                    list.set(i, list.get(j));
                    list.set(j, temp);
                }
            }
        }
    }

    // Sorts medicines in ascending order by quantity (lowest quantity first)
    private void sortByQuantity(List<Medicine> list) {
        for (int i = 0; i < list.size() - 1; i++) {
            for (int j = i + 1; j < list.size(); j++) {
                if (list.get(j).getQuantity() < list.get(i).getQuantity()) {
                    Medicine temp = list.get(i);
                    list.set(i, list.get(j));
                    list.set(j, temp);
                }
            }
        }
    }
}
