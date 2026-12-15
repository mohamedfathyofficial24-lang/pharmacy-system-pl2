package pharmacy.service;

import pharmacy.model.Supplier;
import pharmacy.storage.FileManager;
import java.util.List;
import java.util.ArrayList;
import pharmacy.model.Medicine;
import pharmacy.model.User;
import pharmacy.service.MedicineService;

public class SupplierService {
    private static final String SUPPLIERS_FILE = "suppliers.txt";
    private final FileManager fileManager = new FileManager();
    private final MedicineService medicineService;
    private final AuthService authService;
    private final List<Supplier> suppliers = new ArrayList<>();

    public List<Supplier> getAll() {
        return new ArrayList<>(suppliers);
    }

    public Supplier findById(int supplierID){ // Helps updateSupplier() and deleteSupplier().
        for (Supplier s : suppliers){
            if (s.getId() == supplierID){
                return s;
            }
        }
        return null;
    }

    private int nextId() { // Finds the next ID to add when calling SupplierSurvice.addSupplier() ---
        int max = 0;      // Example, (id 1 -> s1 | id 2 -> s2 | id 3 -> s3), therefore, next id = 3 + 1 = 4.
        for (Supplier s : suppliers){
            if (s.getId() > max){
                max = s.getId();
            }
        }
        return max + 1;
    }

    private void load(){ // Load suppliers from SUPPLIERS_FILE to memory (AKA: List<Supplier> suppliers ||
        suppliers.clear();                                                        // AKA this.suppliers).
        for (String[] row : fileManager.read(SUPPLIERS_FILE)){
            suppliers.add(Supplier.fromRow(String.join("|", row)));
        }
    }

    public SupplierService(AuthService authService){
        this(authService, new MedicineService());
    }

    // Shares the MedicineService with the rest of the app so everybody sees the same medicines.
    public SupplierService(AuthService authService, MedicineService medicineService){
        this.authService = authService;
        this.medicineService = medicineService;
        load();
    }

    // every supplier that supplies this medicine (open to all roles: restocking needs it)
    public List<Supplier> getSuppliersFor(String medicineCode) {
        List<Supplier> result = new ArrayList<>();
        if (medicineCode == null) {
            return result;
        }
        for (Supplier s : suppliers) {
            if (s.supplies(medicineCode)) {
                result.add(s);
            }
        }
        return result;
    }

    private void save() { // Save suppliers from memory to SUPPLIERS_FILE.
        List<String[]> rows = new ArrayList<>();
        for (Supplier s : suppliers) {
            rows.add(s.toRow().split("\\|", -1));
        }
        fileManager.write(SUPPLIERS_FILE, rows);
    }

    public void addSupplier(String name, String company, String phone){
        authService.requirePermission(User.MANAGE_SUPPLIERS);
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required.");
        }
        Supplier s = new Supplier(nextId(), name.trim(), phone, company, new ArrayList<>());
        suppliers.add(s);
        save();
    }

    public void updateSupplier(int id, String name, String company, String phone) {
        authService.requirePermission(User.MANAGE_SUPPLIERS);
        Supplier s = findById(id);
        if (s == null) {
            throw new IllegalArgumentException("No supplier with id " + id);
        }
        // check everything first so a bad value never leaves the supplier half-updated
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required.");
        }
        if (company == null || company.isBlank()) {
            throw new IllegalArgumentException("Company is required.");
        }
        s.setName(name);
        s.setCompany(company);
        s.setPhone(phone);
        save();
    }

    public void deleteSupplier(int id) {
        authService.requirePermission(User.MANAGE_SUPPLIERS);
        for (Supplier s : suppliers) {
            if (s.getId() == id) {
                suppliers.remove(s);
                save();
                break;
            }
        }
    }


    public void assignMedicine(int supplierId, String code){
        authService.requirePermission(User.MANAGE_SUPPLIERS);
        Supplier s = findById(supplierId);
        Medicine m = medicineService.findByCode(code);
        if (s == null) {
            throw new IllegalArgumentException("Supplier " + supplierId + " does not exist.");
        }
        else if (m == null) {
            throw new IllegalArgumentException("Medicine " + code + " does not exist.");
        }
        else if (s.getMedicineCodes().contains(m.getCode())) {
            throw new IllegalArgumentException("Supplier " + supplierId + " already supplies " + m.getCode());
        }
        else {
            s.addMedicine(m.getCode());
            save();
        }
    }

    public void removeMedicine(int supplierId, String code) {
        authService.requirePermission(User.MANAGE_SUPPLIERS);
        Supplier s = findById(supplierId);
        if (s == null) {
            throw new IllegalArgumentException("Supplier " + supplierId + " does not exist.");
        }
        s.removeMedicine(code);   // your existing Supplier method
        save();
    }















}

