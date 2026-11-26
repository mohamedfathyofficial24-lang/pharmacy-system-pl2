package pharmacy.model;

public class Employee extends User{
    @Override
    public String getRole(){
        return "Employee";
    }

    @Override
    public String[] getPermissions(){
        return new String[]{MANAGE_INVENTORY};
    }

    //Constructors
    public Employee() {
        super();
    }

    public Employee(int id, String name, String phone, String username, String password) {
        super(id, name, phone, username, password);
    }
    
}
