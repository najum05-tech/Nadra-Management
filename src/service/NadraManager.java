package service;

import dao.CitizenDAO;
import java.util.List;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import model.CNIC;
import model.Citizen;

public class NadraManager extends NadraOfficer {
    private CitizenDAO dao;
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public NadraManager() {
        dao = new CitizenDAO();
    }

    public NadraManager(String officerId) {
        super(officerId);
        dao = new CitizenDAO();
    }

    // Add citizen
    public boolean addCitizen(Citizen c) throws Exception {
        if (!verifyCitizen(c)) throw new Exception("Invalid citizen data");

        if (c.getCnic() == null || c.getCnic().isEmpty()) {
            if (c.getCnicDetails() == null) c.setCnicDetails(new CNIC());
            c.getCnicDetails().generateCNIC();
            c.setCnic(c.getCnicDetails().getCnicNumber());
        }

        CNIC details = c.getCnicDetails();
        if (details == null) {
            details = new CNIC();
            c.setCnicDetails(details);
        }
        LocalDateTime now = LocalDateTime.now();
        if (details.getIssueDate() == null) details.setIssueDate(now.format(TS));
        if (details.getExpiryDate() == null) details.setExpiryDate(now.plusYears(10).format(TS));

        return dao.insertCitizen(c);
    }

    // Search citizen by CNIC
    public Citizen searchCitizen(String cnic) {
        return dao.getCitizenByCNIC(cnic);
    }

    // Delete citizen by CNIC
    public boolean deleteCitizen(String cnic) {
        return dao.deleteCitizen(cnic);
    }

    // View all citizens
    public List<Citizen> viewAllCitizens() {
        return dao.getAllCitizens();
    }

    public String getLastErrorMessage() {
        return dao.getLastErrorMessage();
    }
}
