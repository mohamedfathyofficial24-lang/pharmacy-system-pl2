package pharmacy.service;

import pharmacy.model.DailySalesReport;
import pharmacy.model.Invoice;
import pharmacy.model.InventoryReport;
import pharmacy.model.Medicine;
import pharmacy.model.User;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
// It does not read any file itself invoices come from SalesService,
// medicines from MedicineService, and the low-stock / expired / near-expiry
// lists from InventoryService, so the report counts always match the
// Inventory module. no stale data from files
// Permission check (VIEW_REPORTS) should be added in R3-T6 through authService.
public class ReportService {

    private final AuthService authService;
    private final SalesService salesService;
    private final MedicineService medicineService;
    private final InventoryService inventoryService;

    public ReportService(AuthService authService,
                         SalesService salesService,
                         MedicineService medicineService,
                         InventoryService inventoryService) {
        this.authService = authService;
        this.salesService = salesService;
        this.medicineService = medicineService;
        this.inventoryService = inventoryService;
    }

    //daily sales
    // All invoices made on the given day, oldest to newest.
    //a day with no sales gives 0 transactions, 0.0 revenue and an empty list no nulls.
    public DailySalesReport getDailySales(LocalDate date) {
        authService.requirePermission(User.VIEW_REPORTS);
        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null");
        }

        List<Invoice> ofThatDay = new ArrayList<>();
        for (Invoice invoice : salesService.getAllInvoices()) {
            if (invoice.getDateTime().toLocalDate().equals(date)) {
                ofThatDay.add(invoice);
            }
        }
        ofThatDay.sort((a, b) -> a.getDateTime().compareTo(b.getDateTime()));

        return new DailySalesReport(date, ofThatDay);
    }

    // transaction details
    //returns The full invoice (with its items) or an error message if there is none.
    public Invoice getTransactionDetails(int invoiceId) {
        authService.requirePermission(User.VIEW_REPORTS);
        for (Invoice invoice : salesService.getAllInvoices()) {
            if (invoice.getId() == invoiceId) {
                return invoice;
            }
        }
        throw new IllegalArgumentException("Invoice " + invoiceId + " not found");
    }

    // inventory report
    // One Row per medicine(sorted by name by MedicineService.list()).
    // The counts and the status come from InventoryService's own lists,
    // so they cannot disagree with the Inventory module.
    public InventoryReport getInventoryReport() {
        authService.requirePermission(User.VIEW_REPORTS);
        Set<String> expired = codesOf(inventoryService.getExpired());
        Set<String> nearExpiry = codesOf(inventoryService.getNearExpiry(InventoryService.NEAR_EXPIRY_DAYS));
        Set<String> lowStock = codesOf(inventoryService.getLowStock(InventoryService.LOW_STOCK_THRESHOLD));

        List<InventoryReport.Row> rows = new ArrayList<>();
        for (Medicine m : medicineService.list()) {
            rows.add(new InventoryReport.Row(
                    m.getCode(),
                    m.getName(),
                    m.getQuantity(),
                    m.getExpiryDate(),
                    statusOf(m.getCode(), expired, nearExpiry, lowStock)));
        }

        return new InventoryReport(rows, lowStock.size(), expired.size(), nearExpiry.size());
    }

    // helpers i use

    // A medicine can be in several lists the row shows the most serious one.
    private String statusOf(String code, Set<String> expired, Set<String> nearExpiry, Set<String> lowStock) {
        if (expired.contains(code)) {
            return InventoryReport.STATUS_EXPIRED;
        }
        if (nearExpiry.contains(code)) {
            return InventoryReport.STATUS_NEAR_EXPIRY;
        }
        if (lowStock.contains(code)) {
            return InventoryReport.STATUS_LOW_STOCK;
        }
        return InventoryReport.STATUS_OK;
    }

    private Set<String> codesOf(List<Medicine> medicines) {
        Set<String> codes = new HashSet<>();
        for (Medicine m : medicines) {
            codes.add(m.getCode());
        }
        return codes;
    }
}
