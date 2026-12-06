package pharmacy.model;
import java.util.ArrayList;
import java.util.List;

public class Supplier extends Person {

    @Override
    public String getRole(){
        return "Supplier";
    }

    // class fields
    private String company;
    private List<String> medicineCodes = new ArrayList<>();

    // Constructors
    public Supplier() {} // empty

    // Supplier with no super()
    public Supplier(String company, List<String> medicineCodes) {
        setCompany(company);
        setMedicineCodes(medicineCodes);
    }

    // full Supplier with id, name, phone.
    public Supplier(int id, String name, String phone, String company, List<String> medicineCodes) {
        super(id, name, phone);
        setCompany(company);
        setMedicineCodes(medicineCodes);
    }

    // Getters
    public String getCompany() {
        return company;
    }

    public List<String> getMedicineCodes() {
        if (medicineCodes == null){
            return new ArrayList<>();
        }
        return new ArrayList<>(medicineCodes);
    }

    // Setters
    public void setCompany(String company) {
        if (company == null || company.isBlank()) {
            throw new IllegalArgumentException("Company cannot be null or blank");
        }
        this.company = company;
    }

    public void setMedicineCodes(List<String> medicineCodes) {
        this.medicineCodes = new ArrayList<>();
        if (medicineCodes != null) {
            for (String code : medicineCodes) {
                addMedicine(code);
            }
        }
    }

    //  ---- methods ----
    // check what this supplier supplies
    public boolean supplies(String code) {
        if (code == null || medicineCodes == null) {
            return false;
        }
        return this.medicineCodes.contains(code.trim());
    }

    // method for adding a medicine to the supplier's inventory
    public void addMedicine(String code) {
        // check if entered code is a blank ""
        if (code == null || code.isBlank()) {
            return;
        }
        // pre-check to eliminate duplicates
        if (!supplies(code)){
            this.medicineCodes.add(code.trim());
        } else {
            System.out.println("Medicine with code " + code + " is already in the supplier's inventory.");
        }
    }

    public void removeMedicine(String code) {
        // check if entered code is a blank ""
        if (code == null || code.isBlank()) {
            return;
        }
        if (supplies(code)){
            this.medicineCodes.remove(code.trim());
        }
    }

    public String toRow() {
        /*  if code is empty, codesJoined = ""
            if not, codesJoined = "code1,code2,code3"  */
        String codesJoined = (medicineCodes == null || medicineCodes.isEmpty())
                ? "" : String.join(",", medicineCodes);

        // returns a string in the format: "id|name|phone|company|code1,code2,code3"
        return  getId() + "|" +
                getName() + "|" +
                getPhone() + "|" +
                getCompany() + "|" +
                codesJoined;
    }

    public static Supplier fromRow(String row) {
        if (row == null || row.isBlank()) {
            throw new IllegalArgumentException("Row cannot be null or blank");
        }

        // split the row into parts, each part starts when "|" is encountered
        // limit -1 allows for trailing empty fields
        String[] parts = row.split("\\|", -1);
        if (parts.length != 5) {
            throw new IllegalArgumentException("Expected 5 fields, got " + parts.length);
        }

        // capture different variables from row
        int id = Integer.parseInt(parts[0].trim());
        String name = parts[1].trim();
        String phone = parts[2].trim();
        String company = parts[3].trim();
        String codesPart = parts[4].trim();

        // create new instance of Supplier with captured variables
        Supplier supplier = new Supplier();
        supplier.setId(id);
        supplier.setName(name);
        supplier.setPhone(phone);
        supplier.setCompany(company);

        // parse the medicine codes from the joined string
        if (!codesPart.isEmpty()) {
            // split string when you see ','
            String[] rawCodes = codesPart.split(",");

            /*  loop through the split codes and add them to supplier using addMedicine method  */
            for (String code : rawCodes) {
                supplier.addMedicine(code);
            }
        }

        return supplier;
    }
}


