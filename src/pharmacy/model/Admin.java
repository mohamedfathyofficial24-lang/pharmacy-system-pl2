package pharmacy.model;

public class Admin extends User {
    @Override
    public String getRole(){
        return "Admin";
    }

    @Override
    public String[] getPermissions(){
        return new String[]{MANAGE_USERS, MANAGE_MEDICINES, MANAGE_SUPPLIERS, VIEW_REPORTS};
    }

    //Constructors
    public Admin() {
        super();
    }

    public Admin(int id, String name, String phone, String username, String password) {
        super(id, name, phone, username, password);
    }
}
