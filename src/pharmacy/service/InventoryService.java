package pharmacy.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import pharmacy.model.Medicine;
import pharmacy.model.Restock;
import pharmacy.model.Supplier;
import pharmacy.storage.FileManager;

public class InventoryService {
    //Constants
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
            medicine.setQuantity(oldQty);
            medicineService.update(medicine);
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
}
