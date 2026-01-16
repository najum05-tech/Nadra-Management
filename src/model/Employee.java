package model;

/**
 * Employee interface demonstrating Abstraction via interface.
 */
public interface Employee {
    boolean verifyCitizen(Citizen c);
    boolean approveCNIC(Citizen c);
}
