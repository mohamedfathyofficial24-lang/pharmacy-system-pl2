package pharmacy.model;
import java.time.LocalDate;

public final class Restock {
    private String medicineCode;
    private int supplierId;
    private int quantity;
    private LocalDate date;

    // constructor:
    // automatically sets the date before restocking
    public Restock(String medicineCode, int supplierId, int quantity) {
        this(medicineCode, supplierId, quantity, LocalDate.now());
    }

    // used in fromRow
    public Restock(String medicineCode, int supplierId, int quantity, LocalDate date) {
        setMedicineCode(medicineCode);
        setSupplierId(supplierId);
        setQuantity(quantity);
        setDate(date);
    }

    // getters:
    public String getMedicineCode() {return medicineCode;}
    public int getSupplierId() {return supplierId;}
    public int getQuantity() {return quantity;}
    public LocalDate getDate() {return date;}

    // setters:
    public void setMedicineCode(String medicineCode) {
        if (medicineCode == null || medicineCode.isBlank()) {
            throw new IllegalArgumentException("Medicine code cannot be null or blank");
        }
        String cleaned = medicineCode.trim();
        if (cleaned.contains("|") || cleaned.contains(",")) {
            throw new IllegalArgumentException("Medicine code cannot contain '|' or ','");
        }
        this.medicineCode = medicineCode.trim();
    }
    public void setSupplierId(int supplierId) {
        this.supplierId = supplierId;
    }
    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Restock quantity must be positive");
        }
        this.quantity = quantity;
    }
    public void setDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null");
        }
        this.date = date;
    }

    public String toRow() {
        return medicineCode + "|"
               + supplierId + "|"
               + quantity + "|"
               + date;
    }

    public static Restock fromRow (String row){
        if (row == null || row.isBlank()) {
            throw new IllegalArgumentException("Row cannot be null or blank");
        }
        String[] parts = row.split("\\|", -1);
        if (parts.length != 4) {
            throw new IllegalArgumentException("Expected 4 fields, got " + parts.length);
        }

        String code = parts[0].trim();
        int supplierId = Integer.parseInt(parts[1].trim());
        int quantity = Integer.parseInt(parts[2].trim());
        LocalDate date = LocalDate.parse(parts[3].trim());

        return new Restock(code, supplierId, quantity, date);
    }
}
