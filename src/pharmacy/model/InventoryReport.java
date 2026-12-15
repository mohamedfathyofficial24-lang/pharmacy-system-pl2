package pharmacy.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Result of ReportService.getInventoryReport().
// One Row per medicine plus the summary counts.
public class InventoryReport {

    public static final String STATUS_EXPIRED = "Expired";
    public static final String STATUS_NEAR_EXPIRY = "Near expiry";
    public static final String STATUS_LOW_STOCK = "Low stock";
    public static final String STATUS_OK = "OK";

    // one Row of the Report
    public static class Row {
        private final String code;
        private final String name;
        private final int quantity;
        private final LocalDate expiryDate;
        private final String status;

        public Row(String code, String name, int quantity, LocalDate expiryDate, String status) {
            this.code = code;
            this.name = name;
            this.quantity = quantity;
            this.expiryDate = expiryDate;
            this.status = status;
        }

        public String getCode() { return code; }
        public String getName() { return name; }
        public int getQuantity() { return quantity; }
        public LocalDate getExpiryDate() { return expiryDate; }
        public String getStatus() { return status; }
    }

    private final List<Row> rows;
    private final int totalCount;
    private final int lowStockCount;
    private final int expiredCount;
    private final int nearExpiryCount;

    public InventoryReport(List<Row> rows, int lowStockCount, int expiredCount, int nearExpiryCount) {
        this.rows = new ArrayList<>(rows);
        this.totalCount = this.rows.size();
        this.lowStockCount = lowStockCount;
        this.expiredCount = expiredCount;
        this.nearExpiryCount = nearExpiryCount;
    }

    // never null and cannot be modified by the caller
    public List<Row> getRows() {
        return Collections.unmodifiableList(rows);
    }

    public int getTotalCount() { return totalCount; }
    public int getLowStockCount() { return lowStockCount; }
    public int getExpiredCount() { return expiredCount; }
    public int getNearExpiryCount() { return nearExpiryCount; }
}
