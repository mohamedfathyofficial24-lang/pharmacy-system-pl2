package pharmacy.model;

public class InvoiceItem {
    //Class fields
    private String medicineCode;
    private String medicineName;
    private double unitPrice;
    private int quantity;

    //Constructors
    public InvoiceItem() {}

    public InvoiceItem(String medicineCode, String medicineName, double unitPrice, int quantity) {
        this.medicineCode = medicineCode;
        this.medicineName = medicineName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    //Getters
    public String getMedicineCode() {
        return medicineCode;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    //Setters
    public void setMedicineCode(String medicineCode) {
        this.medicineCode = medicineCode;
    }

    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    //Methods
    public double getSubtotal() {
        return unitPrice * quantity;
    }

    public String toItemString() {
        return clean(medicineCode) + "~" + clean(medicineName) + "~" + quantity + "~" + unitPrice;
    }

    public static InvoiceItem fromItemString(String str) {
        String[] parts = str.split("~", -1);
        return new InvoiceItem(
                parts[0],
                parts[1],
                Double.parseDouble(parts[3]),
                Integer.parseInt(parts[2])
        );
    }

    public static String clean(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("~", "").replace(";", "").replace("|", "");
    }
}