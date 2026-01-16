package model;

/**
 * Abstract Person class demonstrating Abstraction and Encapsulation.
 */
public abstract class Person {
    private String name;
    private String fatherName;
    private String gender;
    private String dateOfBirth;

    public Person() {
    }

    public Person(String name, String fatherName, String gender, String dateOfBirth) {
        this.name = name;
        this.fatherName = fatherName;
        this.gender = gender;
        this.dateOfBirth = dateOfBirth;
    }

    // Encapsulated fields with getters/setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getFatherName() { return fatherName; }
    public void setFatherName(String fatherName) { this.fatherName = fatherName; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    // Abstract method to demonstrate abstraction and polymorphism (overriding)
    public abstract void displayInfo();

    // Simple destructor-like method for demonstration (not normally used in Java)
   
}
