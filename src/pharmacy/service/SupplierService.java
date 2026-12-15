package pharmacy.service;

import pharmacy.model.Supplier;
import pharmacy.storage.DataFileException;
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
            rows.add(new String[] {
                String.valueOf(s.getId()),
                s.getName(),
                s.getPhone(),
                s.getCompany(),
                String.join(",", s.getMedicineCodes())
            });
        }
        fileManager.write(SUPPLIERS_FILE, rows);
    }

    // Rejects '|' and line breaks because they would corrupt suppliers.txt.
    private static String cleanRequired(String field, String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        return cleanOptional(field, value);
    }

    private static String cleanOptional(String field, String value) {
        String v = value == null ? "" : value.trim();
        if (v.contains("|") || v.contains("\n") || v.contains("\r")) {
            throw new IllegalArgumentException(field + " cannot contain '|' or line breaks.");
        }
        return v;
    }

    public void addSupplier(String name, String company, String phone){
        authService.requirePermission(User.MANAGE_SUPPLIERS);
        String cleanName = cleanRequired("Name", name);
        String cleanCompany = cleanRequired("Company", company);
        String cleanPhone = cleanOptional("Phone", phone);
        Supplier s = new Supplier(nextId(), cleanName, cleanPhone, cleanCompany, new ArrayList<>());
        suppliers.add(s);
        try {
            save();
        } catch (DataFileException e) {
            suppliers.remove(s);
            throw e;
        }
    }

    public void updateSupplier(int id, String name, String company, String phone) {
        authService.requirePermission(User.MANAGE_SUPPLIERS);
        Supplier s = findById(id);
        if (s == null) {
            throw new IllegalArgumentException("No supplier with id " + id);
        }
        // check everything first so a bad value never leaves the supplier half-updated
        String cleanName = cleanRequired("Name", name);
        String cleanCompany = cleanRequired("Company", company);
        String cleanPhone = cleanOptional("Phone", phone);
        String oldName = s.getName();
        String oldCompany = s.getCompany();
        String oldPhone = s.getPhone();
        s.setName(cleanName);
        s.setCompany(cleanCompany);
        s.setPhone(cleanPhone);
        try {
            save();
        } catch (DataFileException e) {
            s.setName(oldName);
            s.setCompany(oldCompany);
            s.setPhone(oldPhone);
            throw e;
        }
    }

    public void deleteSupplier(int id) {
        authService.requirePermission(User.MANAGE_SUPPLIERS);
        for (int i = 0; i < suppliers.size(); i++) {
            Supplier s = suppliers.get(i);
            if (s.getId() == id) {
                suppliers.remove(i);
                try {
                    save();
                } catch (DataFileException e) {
                    suppliers.add(i, s);
                    throw e;
                }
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
        boolean alreadySupplies = false;
        for (String existing : s.getMedicineCodes()) {
            if (existing.equalsIgnoreCase(m.getCode())) {
                alreadySupplies = true;
                break;
            }
        }
        if (alreadySupplies) {
            throw new IllegalArgumentException("Supplier " + supplierId + " already supplies " + m.getCode());
        }
        List<String> oldCodes = s.getMedicineCodes();
        s.addMedicine(m.getCode());
        try {
            save();
        } catch (DataFileException e) {
            s.setMedicineCodes(oldCodes);
            throw e;
        }
    }

    public void removeMedicine(int supplierId, String code) {
        authService.requirePermission(User.MANAGE_SUPPLIERS);
        Supplier s = findById(supplierId);
        if (s == null) {
            throw new IllegalArgumentException("Supplier " + supplierId + " does not exist.");
        }
        List<String> oldCodes = s.getMedicineCodes();
        s.removeMedicine(code);   // your existing Supplier method
        try {
            save();
        } catch (DataFileException e) {
            s.setMedicineCodes(oldCodes);
            throw e;
        }
    }















}

