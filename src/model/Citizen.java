package model;

public class Citizen {
    private String name;
    private String fatherName;
    private String gender;
    private String dateOfBirth;
    private String cnic;
    private String address;
    private String nationality;
    private CNIC cnicDetails;

    public Citizen() {}

    public Citizen(String name, String fatherName, String gender, String dateOfBirth, String address, String nationality) {
        this.name = name;
        this.fatherName = fatherName;
        this.gender = gender;
        this.dateOfBirth = dateOfBirth;
        this.address = address;
        this.nationality = nationality;
        this.cnicDetails = new CNIC();
        this.cnicDetails.generateCNIC();
        this.cnic = this.cnicDetails.getCnicNumber();
    }

    // Getters and setters

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getFatherName() { return fatherName; }
    public void setFatherName(String fatherName) { this.fatherName = fatherName; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getCnic() { return cnic; }
    public void setCnic(String cnic) { this.cnic = cnic; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }

    public CNIC getCnicDetails() { return cnicDetails; }
    public void setCnicDetails(CNIC cnicDetails) { this.cnicDetails = cnicDetails; }
}
