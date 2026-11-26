package pharmacy.model;

public abstract class Person {
    //Class fields
    private String phone;
    private String name;
    private int id;

    //Constructors
    public Person() {} //Empty constructor
    public Person(int id, String name, String phone){   //Takes all variables
        this.id = id;
        this.name = name;
        this.phone = phone;
    } 

    //Getters methods
    public String getPhone(){
        return phone;
    }
    public String getName(){
        return name;
    }
    public int getId(){
        return id;
    }

    //Setter methods
    public void setPhone(String phone){
        this.phone = phone;
    }
    public void setName(String name){
        this.name = name;
    }
    public void setId(int id){
        this.id = id;
    }

    //Additional function
    public abstract String getRole();
}
