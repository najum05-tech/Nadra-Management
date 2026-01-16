package service;

import model.Citizen;
import model.Employee;

/**
 * NadraManager implements Employee: demonstrates interface implementation and polymorphism.
 */
public class NadraOfficer implements Employee {
    private String officerId;

    public NadraOfficer() {
    }

    public NadraOfficer(String officerId) {
        this.officerId = officerId;
    }

    public String getOfficerId() { return officerId; }
    public void setOfficerId(String officerId) { this.officerId = officerId; }

    @Override
    public boolean verifyCitizen(Citizen c) {
        // Basic verification logic: ensure required fields are present
        if (c == null) return false;
        if (c.getName() == null || c.getName().trim().isEmpty()) return false;
        if (c.getCnic() == null || c.getCnic().trim().isEmpty()) return false;
        return true;
    }

    @Override
    public boolean approveCNIC(Citizen c) {
        // For demo, approving if verified
        return verifyCitizen(c);
    }
}
