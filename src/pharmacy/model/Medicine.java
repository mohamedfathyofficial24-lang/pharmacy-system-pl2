package pharmacy.model;
import java.time.LocalDate;

public class Medicine {
    // class fields:
    private String code;
    private String name;
    private double price;
    private String category;
    private int quantity;
    private LocalDate expiryDate;


    // Constructors:
    public Medicine() {} // empty constructor

    public Medicine(String code, String name, double price, String category, int quantity, LocalDate expiryDate) {
        setCode(code);
        setName(name);
        setPrice(price);
        setCategory(category);
        setQuantity(quantity);
        setExpiryDate(expiryDate);
    }

    // Getters:
    public String getCode() {return code;}
    public String getName() {return name;}
    public double getPrice() {return price;}
    public String getCategory() {return category;}
    public int getQuantity() {return quantity;}
    public LocalDate getExpiryDate() {return expiryDate;}

    // Setters:
    public void setCode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Code cannot be null or blank");
        }
        // trimming in setters helps improve consistency
        this.code = code.trim();
    }
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be null or blank");
        }
        this.name = name;
    }
    public void setPrice(double price) {
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        this.price = price;
    }
    public void setCategory(String category) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category cannot be null or blank");
        }
        this.category = category;
    }
    public void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        this.quantity = quantity;
    }
    public void setExpiryDate(LocalDate expiryDate) {
        if (expiryDate == null) {
            throw new IllegalArgumentException("Expiry date cannot be null");
        }
        this.expiryDate = expiryDate;
    }

    // ---- methods ----:
    // returns true if medicine's expiry date's passed
    public boolean isExpired() {
        return expiryDate != null && LocalDate.now().isAfter(expiryDate);
    }

    public boolean isNearExpiry(int days) {
        /*  if specified days are negative or there is
            no expiryDate medicine can't be near expiry  */
        if (days < 0 || expiryDate == null) {
            return false;
        }
        // get today's date
        LocalDate today = LocalDate.now();
        // how many days until expiry
        LocalDate nearExpiryDate = today.plusDays(days);
        return !today.isAfter(expiryDate) && !nearExpiryDate.isBefore(expiryDate);
    }

    public boolean isLowStock(int threshold) {
        if (threshold < 0) {
            throw new IllegalArgumentException("Threshold cannot be negative");
        }
        return quantity < threshold;
    }

    public String toRow() {
        return code + "|" +
                name + "|" +
                price + "|" +
                category + "|" +
                quantity + "|" +
                expiryDate;
    }

    public static Medicine fromRow(String row){
        // validate row is not blank
        if (row == null || row.isBlank()) {
            throw new IllegalArgumentException("Row cannot be null or blank");
        }

        // split the row into parts, each part starts when "|" is encountered
        // limit -1 allows for trailing empty fields
        String[] parts = row.split("\\|", -1);

        // validate row is complete
        if (parts.length != 6) {
            throw new IllegalArgumentException("Expected 6 fields, got " + parts.length);
        }

        /*  parsing is needed to convert values to their respective types
            string parts don't need type-casting/parsing */
        String code = parts[0].trim();
        String name = parts[1].trim();
        double price = Double.parseDouble(parts[2].trim());
        String category = parts[3].trim();
        int quantity = Integer.parseInt(parts[4].trim());
        LocalDate expiryDate = LocalDate.parse(parts[5].trim());

        // create an instance of Medicine from row
        Medicine medicine = new Medicine();
        medicine.setCode(code);
        medicine.setName(name);
        medicine.setPrice(price);
        medicine.setCategory(category);
        medicine.setQuantity(quantity);
        medicine.setExpiryDate(expiryDate);

        return medicine;
    }
}
