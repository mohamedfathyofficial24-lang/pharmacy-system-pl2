package pharmacy.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Invoice {
    //Class fields
    private int id;
    private LocalDateTime dateTime;
    private String pharmacistUsername;
    private List<InvoiceItem> items;

    //Constructors
    public Invoice() {
        this.dateTime = LocalDateTime.now();
        this.items = new ArrayList<>();
    }

    public Invoice(int id, LocalDateTime dateTime, String pharmacistUsername) {
        this.id = id;
        this.dateTime = dateTime;
        this.pharmacistUsername = pharmacistUsername;
        this.items = new ArrayList<>();
    }

    public Invoice(int id, String pharmacistUsername) {
        this(id, LocalDateTime.now(), pharmacistUsername);
    }

    //Getters
    public int getId() {
        return id;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public String getPharmacistUsername() {
        return pharmacistUsername;
    }

    public List<InvoiceItem> getItems() {
        // deep copy so callers cannot mutate the invoice's line items
        List<InvoiceItem> copy = new ArrayList<>();
        for (InvoiceItem item : items) {
            copy.add(new InvoiceItem(item.getMedicineCode(), item.getMedicineName(),
                    item.getUnitPrice(), item.getQuantity()));
        }
        return copy;
    }

    //Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public void setPharmacistUsername(String pharmacistUsername) {
        this.pharmacistUsername = pharmacistUsername;
    }

    //Methods
    public void addItem(InvoiceItem item) {
        if (item == null || item.getQuantity() <= 0) {
            return;
        }

        for (InvoiceItem current : items) {
            if (current.getMedicineCode().equals(item.getMedicineCode())) {
                current.setQuantity(current.getQuantity() + item.getQuantity());
                return;
            }
        }
        items.add(item);
    }

    public void removeItem(String code) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getMedicineCode().equals(code)) {
                items.remove(i);
                return;
            }
        }
    }

    public double getTotal() {
        double total = 0;
        for (InvoiceItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    public String generateReceipt() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        StringBuilder sb = new StringBuilder();

        sb.append("Pharmacy Receipt\n");
        sb.append("Invoice #: ").append(id).append("\n");
        sb.append("Date: ").append(dateTime.format(fmt)).append("\n");
        sb.append("Pharmacist: ").append(pharmacistUsername).append("\n");
        sb.append("----------------------------------------\n");

        for (InvoiceItem item : items) {
            sb.append(String.format("%-18s %2d x %6.2f = %7.2f\n",
                    item.getMedicineName(),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    item.getSubtotal()));
        }

        sb.append("----------------------------------------\n");
        sb.append(String.format("%-32s %7.2f\n", "Total:", getTotal()));

        return sb.toString();
    }

    //File format
    public String[] toRow() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                sb.append(";");
            }
            sb.append(items.get(i).toItemString());
        }

        return new String[]{
                String.valueOf(id),
                dateTime.toString(),
                InvoiceItem.clean(pharmacistUsername),
                sb.toString()
        };
    }

    public static Invoice fromRow(String[] row) {
        int id = Integer.parseInt(row[0]);
        LocalDateTime dateTime = LocalDateTime.parse(row[1]);
        String pharmacist = row[2];

        Invoice invoice = new Invoice(id, dateTime, pharmacist);

        if (row.length > 3 && !row[3].isEmpty()) {
            String[] itemStrings = row[3].split(";");
            for (String s : itemStrings) {
                if (!s.isEmpty()) {
                    invoice.addItem(InvoiceItem.fromItemString(s));
                }
            }
        }

        return invoice;
    }
}