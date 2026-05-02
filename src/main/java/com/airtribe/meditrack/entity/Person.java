package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.Validator;


public abstract class Person extends MedicalEntity {

    private static final long serialVersionUID = 1L;

    
    private String name;
    private int    age;
    private String gender;
    private String phone;
    private String email;

    
    private static int totalPersonsCreated = 0;

   
    static {
        System.out.println("[Person] Static block executed — Person class loaded.");
    }

    
    protected Person(String id, String name, int age, String gender,
                     String phone, String email) {
        super(id);
        this.name   = name;
        this.age    = age;
        this.gender = gender;
        this.phone  = phone;
        this.email  = email;
        totalPersonsCreated++;
    }

    
    public String getName()   { return name; }
    public int    getAge()    { return age; }
    public String getGender() { return gender; }
    public String getPhone()  { return phone; }
    public String getEmail()  { return email; }

    
    public void setName(String name) throws InvalidDataException {
        Validator.requireNonBlank(name, "Name");
        this.name = name;
    }

    public void setAge(int age) throws InvalidDataException {
        Validator.requirePositive(age, "Age");
        this.age = age;
    }

    public void setGender(String gender) throws InvalidDataException {
        Validator.requireNonBlank(gender, "Gender");
        this.gender = gender;
    }

    public void setPhone(String phone) throws InvalidDataException {
        Validator.validatePhone(phone);
        this.phone = phone;
    }

    public void setEmail(String email) throws InvalidDataException {
        Validator.validateEmail(email);
        this.email = email;
    }

    public static int getTotalPersonsCreated() {
        return totalPersonsCreated;
    }

    @Override
    public void validate() throws InvalidDataException {
        Validator.requireNonBlank(name,   "Name");
        Validator.requirePositive(age,    "Age");
        Validator.requireNonBlank(gender, "Gender");
        Validator.validatePhone(phone);
        Validator.validateEmail(email);
    }

    @Override
    public String getDisplayInfo() {
        return String.format("[%s] %s | Age: %d | Gender: %s | Phone: %s | Email: %s",
                getId(), name, age, gender, phone, email);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Person)) return false;
        Person p = (Person) o;
        return getId().equals(p.getId());
    }

    @Override
    public int hashCode() {
        return getId().hashCode();
    }
}
