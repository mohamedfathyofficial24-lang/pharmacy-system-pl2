package pharmacy.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Result of ReportService.getDailySales(date).
public class DailySalesReport {
    private final LocalDate date;
    private final int transactionCount;
    private final double totalRevenue;
    private final List<Invoice> invoices;

    public DailySalesReport(LocalDate date, List<Invoice> invoices) {
        this.date = date;
        this.invoices = new ArrayList<>(invoices);   // own copy
        this.transactionCount = this.invoices.size();

        // the daily total is the sum of the invoice totals (no rounding here)
        double sum = 0;
        for (Invoice invoice : this.invoices) {
            sum += invoice.getTotal();
        }
        this.totalRevenue = sum;
    }

    public LocalDate getDate() {
        return date;
    }

    public int getTransactionCount() {
        return transactionCount;
    }

    // raw value; round to 2 decimals only when displaying
    public double getTotalRevenue() {
        return totalRevenue;
    }

    // never null
    public List<Invoice> getInvoices() {
        return Collections.unmodifiableList(invoices);
    }
}
