package pharmacy.model;

public abstract class User extends Person {
    //Permissions
    public static final String MANAGE_USERS = "MANAGE_USERS";
    public static final String MANAGE_MEDICINES = "MANAGE_MEDICINES";
    public static final String MANAGE_SUPPLIERS = "MANAGE_SUPPLIERS";
    public static final String VIEW_REPORTS = "VIEW_REPORTS";
    public static final String MAKE_SALE = "MAKE_SALE";
    public static final String MANAGE_INVENTORY = "MANAGE_INVENTORY";

    //Class fields
    private String username;
    private String password;

    //Constructors
    public User(){  //Calls for the "Person"'s class empty constructor
        super();
    }
    public User(int id, String name, String phone, String username, String password){   //Sends the data to the other constructor in the "Person" class
        super(id, name, phone);
        this.username = username;
        this.password = password;
    }

    //Getters methods
    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    //Setters methods
    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    //Additional functions
    public abstract String[] getPermissions();
    public boolean hasPermission(String p){ //To check if the user has the required permission or not
        if(p == null){
            return false;
        }

        for(String permission : getPermissions()){
            if(permission.equals(p)){
                return true;
            }
        }

        return false;
    }
    
}
