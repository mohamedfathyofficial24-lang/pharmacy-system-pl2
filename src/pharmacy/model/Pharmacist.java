package pharmacy.model;

public class Pharmacist extends User{
    @Override
    public String getRole(){
        return "Pharmacist";
    }

    @Override
    public String[] getPermissions(){
        return new String[]{MAKE_SALE};
    }

    //Constructors
    public Pharmacist() {
        super();
    }

    public Pharmacist(int id, String name, String phone, String username, String password) {
        super(id, name, phone, username, password);
    }
}
