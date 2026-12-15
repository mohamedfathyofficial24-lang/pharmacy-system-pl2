package pharmacy.service;

import pharmacy.model.Invoice;
import pharmacy.model.InvoiceItem;
import pharmacy.model.Medicine;
import pharmacy.model.User;
import pharmacy.storage.DataFileException;
import pharmacy.storage.FileManager;

import java.util.ArrayList;
import java.time.LocalDateTime;
import java.util.List;

public class SalesService {

    // ------------- class fields
    private static final String MEDICINES_FILE = "medicines.txt";
    private static final String INVOICES_FILE = "invoices.txt";

    private final FileManager fileManager;
    private final AuthService authService;

    // ------------- constructors
    public SalesService(AuthService authService, FileManager fileManager) {
        this.authService = authService;
        this.fileManager = fileManager;
    }


    // ------------- methods
    // getAllInvoices returns a new List containing all the rows from invoices.txt throw fileManager.read
    // (review fileManager.read if needed)
    public java.util.List<Invoice> getAllInvoices() {
        List<Invoice> result = new ArrayList<>();
        for (String[] row : fileManager.read(INVOICES_FILE)) {
            result.add(Invoice.fromRow(row));
        }
        return result;
    }

    // create a new invoice with the next highest ID in the invoice.txt file
    public Invoice startSale(User pharmacist) {
        authService.requirePermission(User.MAKE_SALE);
        // check if this pharmacist exists
        if (pharmacist == null) {
            throw new IllegalArgumentException("Pharmacist cannot be null");
        }
        // check if this registered pharmacist has the permission to make sales
        if (!pharmacist.hasPermission(User.MAKE_SALE)) {
            throw new IllegalArgumentException(pharmacist.getUsername() + " is not allowed to make sales");
        }

        // find the highest invoice ID
        int maxId = 0;
        for (Invoice inv : getAllInvoices()){
            if (inv.getId() > maxId) {
                maxId = inv.getId();
            }
        }
        return new Invoice(maxId + 1, LocalDateTime.now(), pharmacist.getUsername());
    }

    // adds an item to the new invoice
    public void addItem(Invoice invoice, String code, int qty) {
        authService.requirePermission(User.MAKE_SALE);
        // check if the entered qty is <= 0
        if (qty <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Medicine code cannot be null or blank");
        }
        if (invoice == null) {
            throw new IllegalArgumentException("Invoice cannot be null");
        }

        // check if the entered medicine code exists
        Medicine medicine = findIn(loadAllMedicines(), code);
        if (medicine == null) {
            throw new IllegalArgumentException("Medicine with code " + code.trim() + " not found");
        }

        if (medicine.isExpired()){
            throw new IllegalArgumentException(medicine.getName() + " is expired");
        }

        // check if the selected quantity + quantity in cart exceeds available stock
        int qtyInCart = quantityInCart(invoice, code);
        if (qty + qtyInCart > medicine.getQuantity()) {
            throw new IllegalArgumentException("Not enough stock for " + medicine.getName());
        }

        // create a new invoice item and add it to the invoice
        invoice.addItem(new InvoiceItem(medicine.getCode(), medicine.getName(), medicine.getPrice(), qty));
    }

    // removes an item from the invoice
    public void removeItem(Invoice invoice, String code) {
        authService.requirePermission(User.MAKE_SALE);
        if (invoice == null) {
            throw new IllegalArgumentException("Invoice cannot be null");
        }
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Medicine code cannot be null or blank");
        }
        if (quantityInCart(invoice, code) == 0) {
            throw new IllegalArgumentException("Item with code: " + code.trim() + " is not in invoice ");
        }
        invoice.removeItem(code.trim());
    }

    // complete a sale by validating it and saving it to the storage file
    public void completeSale(Invoice invoice) {
        authService.requirePermission(User.MAKE_SALE);
        if (invoice == null) {
            throw new IllegalArgumentException("Invoice cannot be null");
        }

        // validate the invoice is not empty
        List<InvoiceItem> items = invoice.getItems();
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Invoice must have at least one item");
        }

        // two separate loads: 'medicines' will be changed,
        // 'original' stays untouched so the stock can be restored if saving fails
        List<Medicine> medicines = loadAllMedicines();
        List<Medicine> original = loadAllMedicines();

        // recheck quantity, expiry and stock of every item in the invoice
        for (InvoiceItem item : items) {
            if (item == null || item.getQuantity() <= 0) {
                throw new IllegalArgumentException("Item quantity must be greater than 0");
            }
            Medicine medicine = findIn(medicines, item.getMedicineCode());
            if (medicine == null) {
                throw new IllegalArgumentException(item.getMedicineName() + " is not found");
            }
            if (medicine.isExpired()) {
                throw new IllegalArgumentException(medicine.getName() + " is expired");
            }
            if (item.getQuantity() > medicine.getQuantity()) {
                throw new IllegalArgumentException("Not enough stock for " + medicine.getName());
            }
        }

        // all items in the invoice passed: update the stock and save the medicines file
        for(InvoiceItem item : items) {
            Medicine medicine = findIn(medicines, item.getMedicineCode());
            medicine.setQuantity(medicine.getQuantity() - item.getQuantity());
        }
        saveAllMedicines(medicines);


        // append the invoice, if this fails, restore the original file
        try {
            fileManager.append(INVOICES_FILE, invoice.toRow());
        } catch (DataFileException e) {
            saveAllMedicines(original);
            throw e;
        }
    }

    // ------------- helpers
    // findIn looks for specified code in a list of medicine codes
    private Medicine findIn(List<Medicine> medicines, String code) {
        for (Medicine m : medicines) {
            if (m.getCode().equals(code)) {
                return m;
            }
        }
        return null;
    }

    // find a specified medicine code in a list of codes
    private List<Medicine> loadAllMedicines() {
        List<Medicine> result = new ArrayList<>();
        for (String[] row : fileManager.read(MEDICINES_FILE)) {
            result.add(Medicine.fromRow(row));
        }
        return result;
    }

    // updates medicines in the middle of the storage file using write()
    private void saveAllMedicines(List<Medicine> medicines) {
        List<String[]> rows = new ArrayList<>();
        for (Medicine m : medicines) {
            rows.add(m.toRow().split("\\|", -1)); // one column per field (FileManager would turn '|' into spaces)
        }
        fileManager.write(MEDICINES_FILE, rows);
    }

    // how many units of this code are already in the invoice (0 if none)
    private int quantityInCart(Invoice invoice, String code) {
        int total = 0;
        for (InvoiceItem item : invoice.getItems()) {
            if (item.getMedicineCode().equals(code)) {
                total += item.getQuantity();
            }
        }
        return total;
    }
}
